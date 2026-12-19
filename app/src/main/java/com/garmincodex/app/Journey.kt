package com.garmincodex.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter

internal data class QuestDay(val date:LocalDate,val move:Float,val rest:Float,val logged:Boolean) {
    val progress=listOf(move,rest,if(logged)1f else 0f)
    val points=10*progress.count { it>=1f }
}

internal fun questWeek(date:LocalDate,days:List<ConnectedDay>,workouts:List<Workout>,
    journal:List<JournalEntry>,goals:PersonalGoals,need:Int,zone:ZoneId,now:Long):List<QuestDay> {
    val monday=date.minusDays(date.dayOfWeek.value-1L)
    val today=Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val sessions=workouts.filter { it.end>it.start && it.end<=now }.map { it.localDay(zone) }.toSet()
    val entries=journal.map { it.date }.toSet()
    val data=days.associateBy { it.date }
    fun ratio(v:Long?,target:Int)=if(target<=0 || v==null)0f else (v.toDouble()/target).coerceIn(0.0,1.0).toFloat()
    return (0L..6L).map {
        val d=monday.plusDays(it)
        val row=data[d.toString()]
        if(d>today)QuestDay(d,0f,0f,false) else QuestDay(d,
            if(d in sessions)1f else ratio(row?.steps,goals.steps),
            ratio(row?.asleep?.toLong(),need),d.toString() in entries)
    }
}

internal data class JourneyState(val selected:QuestDay,val week:List<QuestDay>,val show:()->Unit)
internal val LocalJourney=staticCompositionLocalOf<JourneyState?> { null }
internal val LocalFocusDate=compositionLocalOf { LocalDate.now() }
internal val Medal=Color(0xFFFFD16B)
private val names=listOf("Move","Rest","Reflect")
@Composable private fun hues()=LocalPulseStyle.current.let { listOf(it.primary,it.violet,Medal) }

@Composable internal fun QuestSeal(day:QuestDay,modifier:Modifier) {
    val colors=hues()
    val reveal=chartEntrance(day)
    Box(modifier.semantics { contentDescription="Daily challenges, ${day.points/10} of 3 complete" },contentAlignment=Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val edge=size.minDimension
            val stroke=edge*.078f
            day.progress.forEachIndexed { i,f ->
                val inset=stroke*(.6f+1.32f*i)
                val side=edge-2*inset
                val offset=Offset(inset,inset)
                val style=Stroke(stroke,cap=StrokeCap.Round)
                drawArc(colors[i].copy(.19f),-90f,360f,false,offset,Size(side,side),style=style)
                if(f>0)drawArc(colors[i],-90f,360f*f*reveal,false,offset,Size(side,side),style=style)
            }
        }
        Text(if(day.points==30)"★" else "${day.points/10}",color=if(day.points==30)Medal else Color.White,fontWeight=FontWeight.Black,fontSize=18.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable internal fun QuestBoard(state:JourneyState,today:LocalDate,goals:PersonalGoals,need:Int,
    dismiss:()->Unit,route:(String,LocalDate)->Unit) {
    val p=LocalPulseStyle.current
    val colors=hues()
    var date by remember(state.selected.date){mutableStateOf(state.selected.date)}
    val day=state.week.first { it.date==date }
    val xp=state.week.sumOf { it.points }
    val badges=listOf(30 to "Spark",90 to "Momentum",150 to "Summit")
    val next=badges.firstOrNull { it.first>xp }
    ModalBottomSheet(onDismissRequest=dismiss,sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true),containerColor=p.surface,contentColor=Color.White) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp).padding(bottom=24.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)){
                    Text("WEEKLY QUEST",letterSpacing=2.sp,color=Medal,fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text("$xp XP",fontWeight=FontWeight.Black,fontSize=42.sp)
                    Text(next?.let { "${it.first-xp} XP to ${it.second}" } ?: "All badges unlocked",color=p.muted)
                }
                QuestSeal(day,Modifier.size(88.dp))
            }
            LinearProgressIndicator(progress={(xp/150f).coerceAtMost(1f)},color=Medal,trackColor=Color.White.copy(.1f),modifier=Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                badges.forEach { (target,name)->Text((if(xp>=target)"★ " else "☆ ")+name,color=if(xp>=target)Medal else p.muted,fontSize=13.sp) }
            }
            Text(date.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")),fontSize=19.sp,fontWeight=FontWeight.Bold)
            Row {
                state.week.forEach { item ->
                    Column(Modifier.weight(1f).background(if(item.date==date)p.primary.copy(.16f) else Color.Transparent,RoundedCornerShape(14.dp))
                        .clickable(enabled=item.date<=today){date=item.date}.padding(vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        Text(item.date.dayOfMonth.toString(),color=if(item.date>today)p.muted.copy(.5f) else Color.White)
                        Text(if(item.date>today)"–" else if(item.points==30)"★" else "${item.points}",color=Medal,fontSize=12.sp)
                    }
                }
            }
            val labels=listOf("${goals.steps} steps or one workout","Sleep goal · ${need/60}h ${need%60}m","Save a journal check-in")
            names.forEachIndexed { i,name ->
                Row(Modifier.fillMaxWidth().background(colors[i].copy(.085f),RoundedCornerShape(18.dp)).clickable { route(name,date) }.padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)){
                        Text(name,fontWeight=FontWeight.Bold,color=colors[i])
                        Text(labels[i],fontSize=13.sp)
                    }
                    Text(if(day.progress[i]>=1)"✓ 10 XP" else "Open ›",color=colors[i])
                }
            }
            Text("Each challenge earns 10 XP once per day. Badges reset Monday. Progress reflects saved records and current goals, including changes to past entries.",color=p.muted,fontSize=12.sp)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton(onClick={route("train",date)}){Text("View workouts")}
                TextButton(onClick={route("history",date)}){Text("Explore trends")}
            }
        }
    }
}
