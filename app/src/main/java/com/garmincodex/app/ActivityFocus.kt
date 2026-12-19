package com.garmincodex.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal fun movementWeek(end:LocalDate,history:List<ConnectedDay>,day:ConnectedDay?):List<Pair<LocalDate,ConnectedDay?>> {
    val byDate=history.associateBy { it.date }
    return (6 downTo 0).map { n ->
        val date=end.minusDays(n.toLong())
        date to if(n==0)day else byDate[date.toString()]
    }
}

@Composable internal fun ActivityFocus(day:ConnectedDay?,sync:SyncState,goals:PersonalGoals,
    history:List<ConnectedDay>,onDetail:(String)->Unit,onConnection:()->Unit,onDate:(String)->Unit) {
    val p=LocalPulseStyle.current
    val end=day?.let { LocalDate.parse(it.date) } ?: LocalDate.now()
    val week=remember(day,history,end){movementWeek(end,history,day)}
    var index by remember(end){mutableIntStateOf(6)}
    val (date,record)=week[index]
    val goal=goals.steps.coerceAtLeast(1)
    val max=maxOf(goal.toLong(),week.maxOfOrNull { it.second?.steps ?: 0L } ?: 0L)
    val reveal=chartEntrance(end)
    val tone=p.primary
    val ink=Color.White
    val anchor=rememberAnchor()
    val now by produceState(java.time.LocalDateTime.now()) {
        while(true){ kotlinx.coroutines.delay(60000);value=java.time.LocalDateTime.now() }
    }
    val summary=dayStory(day,history,goals,sync,now)
    val journey=LocalJourney.current
    Column(Modifier.then(anchor.modifier).fillMaxWidth().lightCard(p,tone,32,.24f)
        .padding(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text("Daily activity",color=tone,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                Text(if(index==6)summary else date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+" · "+
                    (record?.steps?.let { "%,d steps".format(it) } ?: "No steps shared"),color=ink,fontWeight=FontWeight.Bold,fontSize=21.sp,lineHeight=25.sp,letterSpacing=(-.5).sp)
                Text("Steps  /  7 days",color=p.muted,fontSize=11.sp)
            }
            if(journey!=null) Column(Modifier.clickable(role=Role.Button,onClick=journey.show),horizontalAlignment=Alignment.CenterHorizontally) {
                QuestSeal(journey.selected,Modifier.size(84.dp))
                Text("${journey.selected.points} XP  ›",color=Medal,fontWeight=FontWeight.Bold,fontSize=12.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top=6.dp)) {
            week.forEachIndexed { i,(d,item) ->
                val steps=item?.steps
                val selected=i==index
                Column(Modifier.weight(1f).selectable(selected,onClick={index=i})
                    .semantics { contentDescription="Steps on $d, "+(steps?.toString() ?: "not shared") },
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Canvas(Modifier.fillMaxWidth().height(34.dp)) {
                        val w=size.width*.64f
                        val h=size.height
                        val x=(size.width-w)/2
                        val r=CornerRadius(w*.35f)
                        drawRoundRect(ink.copy(.075f),Offset(x,0f),Size(w,h),r)
                        if(steps!=null) {
                            val filled=(h*steps.toFloat()/max*reveal).coerceIn(2.dp.toPx(),h)
                            drawRoundRect(if(selected)tone else tone.copy(.45f),Offset(x,h-filled),Size(w,filled),r)
                        } else drawCircle(ink.copy(.45f),2.dp.toPx(),Offset(size.width/2,h-5.dp.toPx()))
                        if(steps!=null && steps>=goal && reveal>.9f)
                            drawCircle(p.background,2.dp.toPx(),Offset(size.width/2,(h-h*steps.toFloat()/max+6.dp.toPx()).coerceAtMost(h-2.dp.toPx())))
                    }
                    Text(d.format(DateTimeFormatter.ofPattern("EE")).take(2),fontSize=11.sp,color=ink,fontWeight=if(selected)FontWeight.Black else FontWeight.Normal)
                }
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text(if(record==null || record.activitySource=="legacy")"Check source ›" else StepWindows.label(record.activitySource)+" ›",
                color=ink,fontSize=12.sp,modifier=Modifier.weight(1f).clickable(onClick=onConnection).padding(vertical=8.dp))
            Text(if(index==6)"Step details ↗" else "Open day ↗",color=ink,fontWeight=FontWeight.Bold,fontSize=12.sp,
                modifier=Modifier.clickable { if(index==6)anchor.open { onDetail("steps") } else onDate(date.toString()) }.padding(vertical=8.dp))
        }
    }
}

@Composable internal fun WeekTotals(history:List<ConnectedDay>,day:ConnectedDay?,goals:PersonalGoals) {
    val end=day?.let { LocalDate.parse(it.date) } ?: LocalDate.now()
    val days=movementWeek(end,history,day).mapNotNull { it.second }
    val steps=days.mapNotNull { it.steps }
    val active=days.mapNotNull { it.activeCalories }
    JournalCard("LAST SEVEN DAYS") {
        Text("Goal days",fontSize=21.sp,fontWeight=FontWeight.Bold)
        Text("Steps  ·  ${steps.count { it>=goals.steps }} reached  /  ${steps.size} recorded")
        Text("Active calories  ·  ${active.count { it>=goals.activeCalories }} reached  /  ${active.size} recorded")
    }
}

internal fun dayStory(day:ConnectedDay?,history:List<ConnectedDay>,goals:PersonalGoals,sync:SyncState,
    now:java.time.LocalDateTime):String {
    if(day==null || sync.lastError.isNotBlank() || unavailableForMetric(sync,"activity"))return dailyTakeaway(day,sync,goals)
    val date=LocalDate.parse(day.date)
    if(date!=now.toLocalDate())return day.steps?.let { "%,d steps on %s".format(it,date.format(DateTimeFormatter.ofPattern("d MMM"))) } ?: "No steps shared for this day"
    if(now.hour<11 && day.asleep!=null && !unavailableForMetric(sync,"sleep")){
        val prior=movementWeek(date,history,day).dropLast(1).mapNotNull { it.second?.asleep }
        val sleep="${day.asleep/60}h ${day.asleep%60}m asleep"
        if(prior.size<3)return sleep+" last night"
        val delta=day.asleep-prior.average().toInt()
        return sleep+when {
            delta==0 -> " · on your recent average"
            delta>0 -> " · $delta min above your recent average"
            else -> " · ${-delta} min below your recent average"
        }
    }
    if(now.hour>=18 && day.steps!=null) {
        val hits=movementWeek(date,history,day).mapNotNull { it.second?.steps }.count { it>=goals.steps }
        if(day.steps>=goals.steps)return "Step goal reached on $hits of the last 7 days"
        if(day.activeCalories==null)return "%,d steps recorded so far".format(day.steps)
    }
    return dailyTakeaway(day,sync,goals)
}
