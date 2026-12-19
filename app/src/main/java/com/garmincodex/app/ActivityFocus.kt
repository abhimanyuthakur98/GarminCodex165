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
    val ink=tileInk(tone)
    Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(tone,lerp(tone,p.secondary,.58f))),RoundedCornerShape(30.dp))
        .padding(horizontal=18.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text("Daily activity",color=ink,fontSize=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
            Text("7 days · Steps",color=ink.copy(.8f),fontSize=12.sp)
        }
        Text(if(index==6)dailyTakeaway(day,sync,goals) else date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+" · "+
            (record?.steps?.let { "%,d steps".format(it) } ?: "No steps shared"),color=ink,fontWeight=FontWeight.SemiBold,fontSize=20.sp,lineHeight=23.sp)
        Row(Modifier.fillMaxWidth().padding(top=6.dp)) {
            week.forEachIndexed { i,(d,item) ->
                val steps=item?.steps
                val selected=i==index
                Column(Modifier.weight(1f).selectable(selected,onClick={index=i})
                    .semantics { contentDescription="Steps on $d, "+(steps?.toString() ?: "not shared") },
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Canvas(Modifier.fillMaxWidth().height(55.dp)) {
                        val w=size.width*.62f
                        val h=size.height
                        val x=(size.width-w)/2
                        val r=CornerRadius(w*.35f)
                        drawRoundRect(ink.copy(.075f),Offset(x,0f),Size(w,h),r)
                        if(steps!=null) {
                            val filled=(h*steps.toFloat()/max*reveal).coerceIn(2.dp.toPx(),h)
                            drawRoundRect(if(selected)ink else ink.copy(.49f),Offset(x,h-filled),Size(w,filled),r)
                        } else drawCircle(ink.copy(.45f),2.dp.toPx(),Offset(size.width/2,h-5.dp.toPx()))
                        if(steps!=null && steps>=goal && reveal>.9f)
                            drawCircle(tone,2.dp.toPx(),Offset(size.width/2,(h-h*steps.toFloat()/max+6.dp.toPx()).coerceAtMost(h-2.dp.toPx())))
                    }
                    Text(d.format(DateTimeFormatter.ofPattern("EE")).take(2),fontSize=11.sp,color=ink,fontWeight=if(selected)FontWeight.Black else FontWeight.Normal)
                }
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text(if(day==null || day.activitySource=="legacy")"Check source ›" else StepWindows.label(day.activitySource)+" ›",
                color=ink,fontSize=12.sp,modifier=Modifier.weight(1f).clickable(onClick=onConnection).padding(vertical=8.dp))
            Text(if(index==6)"Step details ↗" else "Open day ↗",color=ink,fontWeight=FontWeight.Bold,fontSize=12.sp,
                modifier=Modifier.clickable { if(index==6)onDetail("steps") else onDate(date.toString()) }.padding(vertical=8.dp))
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
