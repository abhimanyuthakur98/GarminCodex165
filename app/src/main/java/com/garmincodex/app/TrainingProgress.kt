package com.garmincodex.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter

internal data class TrainingBlock(val monday:LocalDate,val workouts:List<Workout>) {
    val duration = workouts.sumOf { it.end-it.start }
    private val distances = workouts.mapNotNull { RunningMetrics.valid(it.distanceMeters) }
    val meters = distances.takeIf { it.isNotEmpty() }?.sum()
    val missing = workouts.size-distances.size
}

// Assign a whole session to its start week so that distance and time stay together.
internal fun trainingBlocks(rows:List<Workout>,last:LocalDate,zone:ZoneId,sport:String):List<TrainingBlock> {
    val first = last.minusWeeks(7)
    val groups = rows.filter { sport=="Overview" || sportOf(it)==sport }.groupBy {
        val day = it.localDay(zone)
        day.minusDays(day.dayOfWeek.value-1L)
    }
    return (0L..7L).map {
        val monday = first.plusWeeks(it)
        TrainingBlock(monday,groups[monday].orEmpty())
    }
}

@Composable internal fun TrainingProgress(rows:List<Workout>,start:LocalDate,zone:ZoneId,sport:String,
    miles:Boolean,open:(String)->Unit,jump:(LocalDate)->Unit) {
    val p = LocalPulseStyle.current
    val blocks = remember(rows,start,zone,sport) { trainingBlocks(rows,start,zone,sport) }
    val all = remember(blocks) { blocks.flatMap { it.workouts } }
    if(all.isEmpty()) return
    val fmt = DateTimeFormatter.ofPattern("d MMM")
    var metric by rememberSaveable { mutableIntStateOf(0) }
    var focus by rememberSaveable(start.toEpochDay(),sport) { mutableIntStateOf(7) }
    val active = blocks[focus]
    val values = blocks.map { when(metric) {
        0 -> it.duration.toDouble()
        1 -> it.workouts.size.toDouble()
        else -> it.meters ?: 0.0
    } }
    val peak = values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val accent = listOf(p.primary,p.violet,p.warm)[metric]
    val reveal = chartEntrance(Triple(metric,start,sport))
    fun label(b:TrainingBlock) = when(metric) {
        0 -> trainingTime(b.duration)
        1 -> if(b.workouts.size==1) "1 session" else "${b.workouts.size} sessions"
        else -> b.meters?.let { RunningMetrics.distance(it,miles) } ?: "—"
    }
    Column(Modifier.fillMaxWidth().background(p.surface,RoundedCornerShape(26.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text("8 weeks · $sport",fontWeight=FontWeight.SemiBold,fontSize=18.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            listOf("Time","Starts","Distance").forEachIndexed { i,name ->
                FilterChip(selected=metric==i,onClick={metric=i},label={Text(name,fontSize=12.sp)})
            }
        }
        Text(label(active),color=accent,fontWeight=FontWeight.Bold,fontSize=28.sp)
        Text(active.monday.format(fmt)+" – "+active.monday.plusDays(6).format(fmt)+
            if(LocalDate.now() in active.monday..active.monday.plusDays(6)) " · In progress" else "",color=p.muted)
        Row(Modifier.fillMaxWidth()) {
            blocks.forEachIndexed { i,b ->
                val unknown = metric==2 && b.missing>0 && b.meters==null
                val desc = "Week of ${b.monday}, "+if(unknown) "distance unavailable" else label(b)
                Column(Modifier.weight(1f).clickable { focus=i }.semantics { contentDescription=desc; selected=i==focus },
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Box(Modifier.height(84.dp),contentAlignment=Alignment.BottomCenter) {
                        if(unknown) Text("—",color=p.muted)
                        else Box(Modifier.width(19.dp).height((4f+76f*reveal*(values[i]/peak).toFloat()).dp)
                            .background(if(i==focus) accent else accent.copy(alpha=.35f),RoundedCornerShape(6.dp)))
                    }
                    Text(b.monday.dayOfMonth.toString(),fontSize=12.sp,color=if(i==focus) accent else p.muted)
                }
            }
        }
        if(metric==2 && blocks.any { it.missing>0 })
            Text("Recorded distances only · ${active.missing} missing in selected week",fontSize=12.sp,color=p.warm)
        Text("Weeks start Monday · Full sessions counted by start date",fontSize=12.sp,color=p.muted)
        if(focus!=7) TextButton(onClick={jump(active.monday)}) { Text("Open selected week ›") }
        HorizontalDivider(color=p.muted.copy(alpha=.2f))
        Text("Highlights · 8 weeks",fontWeight=FontWeight.SemiBold)
        @Composable fun highlight(title:String,w:Workout,value:String) {
            Row(Modifier.fillMaxWidth().clickable { open(w.id) }.heightIn(min=54.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title)
                    Text(sportOf(w)+" · "+w.localDay(zone).format(fmt),fontSize=12.sp,color=p.muted)
                }
                Text("$value  ›",color=p.primary,fontWeight=FontWeight.SemiBold)
            }
        }
        all.maxByOrNull { it.end-it.start }?.let { highlight("Longest",it,trainingTime(it.end-it.start)) }
        all.maxByOrNull { RunningMetrics.valid(it.distanceMeters) ?: 0.0 }
            ?.takeIf { (RunningMetrics.valid(it.distanceMeters) ?: 0.0)>0 }
            ?.let { highlight("Farthest",it,RunningMetrics.distance(it.distanceMeters,miles)) }
    }
}
