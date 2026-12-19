package com.garmincodex.app

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

internal enum class TrendMetric(val title:String,val unit:String) {
    SLEEP("Sleep","min"),RECOVERY("Recovery","%"),STRAIN("Strain","/21"),STEPS("Steps","steps"),CALORIES("Active calories","kcal"),HR("Overnight HR","bpm"),DAILY_HR("Heart rate","bpm"),RESTING_HR("Resting HR","bpm"),HRV("HRV","ms"),ENERGY("Total energy","kcal");
    fun value(d:ConnectedDay):Double?=when(this){SLEEP->d.asleep?.toDouble();RECOVERY->d.recovery?.toDouble();STRAIN->if(d.coveredMinutes>0)Scores.strain(d.load) else null;STEPS->d.steps?.toDouble();CALORIES->d.activeCalories;HR->d.overnightHr;DAILY_HR->d.hrAverage?.toDouble();RESTING_HR->d.restingHr;HRV->d.hrv;ENERGY->d.calories}
    fun format(value:Double?):String=if(value==null) "No record" else when(this){SLEEP->"${value.toInt()/60}h ${value.toInt()%60}m";STRAIN->String.format(java.util.Locale.US,"%.1f /21",value);else->"${value.roundToInt()} $unit"}
}
@Composable internal fun TrendsExplorer(days:List<ConnectedDay>,onAge:(()->Unit)?=null,onDay:(String)->Unit) {
    val palette = LocalPulseStyle.current
    val Lime = palette.primary

    var metricName by rememberSaveable{mutableStateOf(TrendMetric.SLEEP.name)}
    val focus=LocalFocusDate.current
    val metric=TrendMetric.valueOf(metricName)
    var mode by rememberSaveable{mutableStateOf("History")}
    var period by rememberSaveable{mutableIntStateOf(7)}
    var menu by remember{mutableStateOf(false)}
    var periodMenu by remember{mutableStateOf(false)}
    Row(Modifier.fillMaxWidth(),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
        PageHeading("Trends","YOUR HISTORY",modifier=Modifier.weight(1f))
        if(onAge!=null) FilledTonalButton(onClick=onAge){Text("Fitness Age")}
    }
    Row(Modifier.fillMaxWidth().lightCard(palette,palette.primary,24,.15f).padding(horizontal=10.dp,vertical=4.dp),horizontalArrangement=Arrangement.SpaceBetween) {
        Box {TextButton(onClick={menu=true}){Text(metric.title+" ▾")};DropdownMenu(menu,{menu=false}){TrendMetric.entries.forEach{m->DropdownMenuItem(text={Text(m.title)},onClick={metricName=m.name;menu=false})}}}
        if(mode!="Weekly") Box {TextButton(onClick={periodMenu=true}){Text("$period days ▾")};DropdownMenu(periodMenu,{periodMenu=false}){listOf(7,14,30).forEach{n->DropdownMenuItem(text={Text("$n days")},onClick={period=n;periodMenu=false})}}}
    }
    PulseTabs(listOf("History","Usual range","Weekly"),mode,{mode=it},scrollable=false)
    key(metric,mode,period,focus) {
        Column(pageMotion(Triple(metric,mode,period)),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            if(mode=="Weekly") {
                val report=DailyCoach.weekly(days,focus,metric::value)
                JournalCard("WEEKLY AVERAGES") {
                    Text(metric.format(report.current),fontSize=32.sp,fontWeight=FontWeight.Bold)
                    MetricBars(listOf(Triple("Last 7 days",report.current,metric.format(report.current)),Triple("Previous 7",report.previous,metric.format(report.previous))))
                    Text("${report.currentDays}/7 days recorded · previous ${report.previousDays}/7",color=Color.Gray,fontSize=12.sp)
                    Text(if(report.currentDays==7 && report.previousDays==7) "7 recorded days in each week" else "Partial weeks · compare with care",color=Lime,fontSize=12.sp)
                    Text(if(focus==LocalDate.now())"Today excluded" else "Before $focus",color=Color.Gray,fontSize=11.sp)
                }
            } else {
                TrendPlot(days,metric,period,mode=="Usual range",onDay,focus)
            }
        }
    }
    HorizontalDivider(color=palette.line)
    if(focus==LocalDate.now()) TrendOverview(days)
}
@Composable internal fun TrendPlot(days:List<ConnectedDay>,metric:TrendMetric,period:Int,baseline:Boolean,onDay:(String)->Unit,endDate:LocalDate=LocalDate.now()) {
    val palette = LocalPulseStyle.current
    val Lime = palette.primary

    val today=LocalDate.now()
    val dates=remember(endDate,period){(period-1 downTo 0).map{endDate.minusDays(it.toLong())}}
    val byDate=remember(days){days.distinctBy{it.date}.associateBy{it.date}}
    val values=remember(byDate,dates,metric){dates.map{byDate[it.toString()]?.let(metric::value)}}
    val bands=remember(days,dates,metric,baseline){dates.map{if(baseline)PersonalBaseline.calculate(days,it,metric::value) else null}}
    var selected by rememberSaveable(metric,period,baseline,endDate){mutableIntStateOf(period-1)}
    val date=dates[selected]
    val known=values.filterNotNull()
    val range=known+bands.filterNotNull().flatMap{listOf(it.lower,it.upper)}
    val bars=metric in listOf(TrendMetric.STEPS,TrendMetric.CALORIES,TrendMetric.ENERGY,TrendMetric.SLEEP)
    val (floor,ceiling)=plotLimits(range,bars,metric==TrendMetric.SLEEP)
    val accent=when(metric){
        TrendMetric.SLEEP -> palette.violet
        TrendMetric.CALORIES,TrendMetric.ENERGY -> palette.warm
        TrendMetric.HR,TrendMetric.DAILY_HR,TrendMetric.RESTING_HR -> Color(0xFFFF839D)
        else -> Lime
    }
    val reveal=chartEntrance()
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            Column(Modifier.weight(1f)){
                Text(date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+if(date==today)" · so far" else "",fontSize=13.sp,color=palette.muted)
                androidx.compose.foundation.text.BasicText(metric.format(values[selected]),maxLines=1,
                    autoSize=androidx.compose.foundation.text.TextAutoSize.StepBased(18.sp,36.sp),
                    style=androidx.compose.ui.text.TextStyle(color=accent,fontWeight=FontWeight.Bold))
            }
            TextButton(onClick={onDay(date.toString())},enabled=byDate[date.toString()]!=null){Text("Open day ›")}
        }
        Text(if(known.isEmpty())"No records in this period" else
            "Average  ${metric.format(known.average())}    ·    ${known.size} of $period days",fontSize=14.sp)
        val height=186.dp
        Row(Modifier.fillMaxWidth().padding(top=10.dp)){
            Column(Modifier.width(49.dp).height(height),verticalArrangement=Arrangement.SpaceBetween){
                for(i in 4 downTo 0){
                    val tick=floor+(ceiling-floor)*i/4
                    val axis=when(metric){
                        TrendMetric.SLEEP -> if(tick%60.0==0.0)"${(tick/60).toInt()}h" else "%.1fh".format(tick/60)
                        TrendMetric.STRAIN -> "%.1f".format(tick)
                        else -> if(tick>=10000)"%.1fk".format(tick/1000) else tick.roundToInt().toString()
                    }
                    Text(axis,fontSize=11.sp,color=palette.muted,maxLines=1)
                }
            }
            Column(Modifier.weight(1f)) {
                Canvas(Modifier.fillMaxWidth().height(height).padding(vertical=8.dp)
                    .semantics{contentDescription="${metric.title} trend chart. Use date slider below."}
                    .chartScrub(Triple(metric,period,endDate)){selected=chartIndex(it,period)}) {
                    val width=size.width/period
                    fun y(value:Double)=size.height*(1-(value-floor)/(ceiling-floor)).toFloat()
                    repeat(5){i->drawLine(Color.White.copy(.12f),Offset(0f,size.height*i/4),Offset(size.width,size.height*i/4))}
                    val cursor=(selected+.5f)*width
                    drawLine(accent.copy(.35f),Offset(cursor,0f),Offset(cursor,size.height),1.dp.toPx())
                    clipRect(left=-5.dp.toPx(),top=-6.dp.toPx(),right=size.width*reveal+5.dp.toPx(),bottom=size.height+6.dp.toPx()){
                        dates.indices.forEach { i ->
                            val x=(i+.5f)*width
                            val v=values[i]
                            val tint=if(i==selected)accent else accent.copy(.56f)
                            if(v==null) drawCircle(palette.muted,1.6.dp.toPx(),Offset(x,size.height))
                            else if(bars){
                                val top=y(v).coerceAtMost(size.height-3.dp.toPx())
                                drawRoundRect(Brush.verticalGradient(listOf(tint,tint.copy(alpha=if(i==selected).67f else .24f)),top,size.height),
                                    Offset(x-width*.32f,top),androidx.compose.ui.geometry.Size(width*.64f,size.height-top),androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                            } else {
                                val point=Offset(x,y(v))
                                if(i>0)values[i-1]?.let { previous ->
                                    drawLine(accent,Offset(x-width,y(previous)),point,2.dp.toPx(),StrokeCap.Round)
                                }
                                drawCircle(accent,if(period==30)1.7.dp.toPx() else 3.dp.toPx(),point)
                            }
                            bands[i]?.let { b ->
                                drawRect(palette.secondary.copy(.34f),Offset(i*width,y(b.upper)),androidx.compose.ui.geometry.Size(width,(y(b.lower)-y(b.upper)).coerceAtLeast(2.dp.toPx())))
                            }
                        }
                        values[selected]?.let { v ->
                            drawCircle(palette.background,5.dp.toPx(),Offset(cursor,y(v)))
                            drawCircle(Color.White,3.dp.toPx(),Offset(cursor,y(v)))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth()){
                    dates.forEachIndexed { i,d ->
                        val visible=period==7 || i%(if(period==14)3 else 6)==0
                        Box(Modifier.weight(1f),contentAlignment=androidx.compose.ui.Alignment.Center){
                            if(visible)Text(d.dayOfMonth.toString(),modifier=Modifier.wrapContentWidth(unbounded=true),color=if(i==selected)accent else palette.muted,fontSize=11.sp,maxLines=1)
                        }
                    }
                }
            }
        }
        val fmt=DateTimeFormatter.ofPattern("d MMM")
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            TextButton(enabled=selected>0,onClick={selected--},modifier=Modifier.semantics{contentDescription="Previous chart day"}){Text("‹ Prev")}
            Text(dates.first().format(fmt)+" – "+dates.last().format(fmt),fontSize=12.sp,color=palette.muted)
            TextButton(enabled=selected<dates.lastIndex,onClick={selected++},modifier=Modifier.semantics{contentDescription="Next chart day"}){Text("Next ›")}
        }
        Slider(selected.toFloat(),{selected=it.roundToInt()},valueRange=0f..(period-1).toFloat(),steps=period-2,modifier=Modifier.semantics{contentDescription="Select trend date"})
        if(baseline) Text(bands[selected]?.let{"Usual: ${metric.format(it.lower)} – ${metric.format(it.upper)}"} ?: "Needs 7 prior recorded days",fontSize=12.sp,color=palette.violet)
        Text(metricSource(byDate[date.toString()],metricKind(metric)),fontSize=12.sp,color=palette.muted)
        Text("Low  "+metric.format(known.minOrNull())+"     ·     High  "+metric.format(known.maxOrNull()),fontSize=13.sp)
        ChartExplanation(if(baseline) "Green shading is the middle 50% of the preceding 14 days, requiring 7 values. It describes your history, not a clinical healthy range. Missing days remain gaps." else "Tap, drag horizontally or use the date controls to inspect a date. Missing days remain gaps; zero values are real records. Only locally imported history appears. Today may be incomplete.")
    }
}

internal fun plotLimits(values:List<Double>,bars:Boolean,sleep:Boolean=false):Pair<Double,Double> {
    val low=values.minOrNull() ?: 0.0
    val high=values.maxOrNull() ?: 0.0
    if(sleep)return 0.0 to 120.0*kotlin.math.ceil(high/120.0).coerceAtLeast(1.0)
    val padding=maxOf(2.0,(high-low)*.15)
    val bottom=if(bars)0.0 else kotlin.math.floor((low-padding).coerceAtLeast(0.0))
    val step=kotlin.math.ceil(((if(bars)high else high+padding)-bottom)/4).coerceAtLeast(1.0)
    return bottom to bottom+4*step
}
