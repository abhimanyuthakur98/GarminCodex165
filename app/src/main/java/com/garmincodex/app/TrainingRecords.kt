package com.garmincodex.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class TrainingRecord(val title:String,val workout:Workout,val distance:Boolean=false)

internal fun trainingRecords(items:List<Workout>,sport:String):List<TrainingRecord> {
    val rows=items.filter { it.end>it.start && (sport=="Overview" || sportOf(it)==sport) }
    val measured=rows.filter { (RunningMetrics.valid(it.distanceMeters) ?: 0.0)>0 }
    val targets=when(sport) {
        "Running" -> listOf(1000,5000,10000,21097,42195)
        "Walking" -> listOf(1000,5000,10000)
        "Cycling" -> listOf(10000,20000,40000,50000,100000)
        "Swimming","Open water" -> listOf(400,1000,1500)
        else -> emptyList()
    }
    return buildList {
        rows.maxByOrNull { it.end-it.start }?.let { add(TrainingRecord("Longest session",it)) }
        measured.maxByOrNull { it.distanceMeters!! }?.let { add(TrainingRecord("Farthest session",it,true)) }
        for(target in targets) {
            val meters=if(target==21097)21097.5 else target.toDouble()
            val best=measured.filter { it.distanceMeters!! in meters..(meters*1.02) }
                .minByOrNull { it.end-it.start } ?: continue
            val name=when(target) {
                21097 -> "Half marathon"
                42195 -> "Marathon"
                else -> if(target%1000==0) "${target/1000} km" else "$target m"
            }
            add(TrainingRecord("Fastest · $name",best))
        }
    }
}

internal data class TrainingPeriod(val blocks:List<TrainingBlock>) {
    val total=blocks.sumOf { it.duration }
    val sessions=blocks.sumOf { it.workouts.size }
    val weeks=blocks.count { it.workouts.isNotEmpty() }
}

private fun recordTime(ms:Long):String {
    val seconds=ms/1000
    return if(seconds==0L) "<1 s" else String.format(Locale.US,"%d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60)
}

@Composable internal fun TrainingRecordsPanel(rows:List<Workout>,sport:String,today:LocalDate,zone:ZoneId,
    miles:Boolean,open:(String)->Unit) {
    val p=LocalPulseStyle.current
    val fmt=DateTimeFormatter.ofPattern("d MMM yyyy")
    val records=remember(rows,sport) { trainingRecords(rows,sport) }
    val monday=today.minusDays(today.dayOfWeek.value-1L)
    val blocks=remember(rows,sport,monday,zone) { trainingBlocks(rows,monday.minusWeeks(1),zone,sport) }
    val recent=TrainingPeriod(blocks.takeLast(4))
    val prior=TrainingPeriod(blocks.take(4))
    Column(Modifier.fillMaxWidth().background(p.surface,RoundedCornerShape(24.dp)).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("$sport · Training consistency",fontWeight=FontWeight.Bold,fontSize=18.sp)
        Text("${recent.weeks} of 4 weeks",fontSize=30.sp,color=p.primary,fontWeight=FontWeight.Bold)
        Text("With recorded sessions · Last four full weeks",color=p.muted,fontSize=12.sp)
        val peak=maxOf(recent.total,prior.total,1L)
        listOf(recent,prior).forEachIndexed { i,period ->
            val from=period.blocks.first().monday
            val tint=if(i==0)p.primary else p.violet
            Text(from.format(DateTimeFormatter.ofPattern("d MMM"))+" – "+from.plusDays(27).format(fmt),fontSize=12.sp,color=p.muted)
            Text(if(period.sessions==0)"No sessions recorded" else trainingTime(period.total)+" · ${period.sessions} sessions")
            Box(Modifier.fillMaxWidth().height(8.dp).background(p.muted.copy(alpha=.16f),RoundedCornerShape(8.dp))) {
                Box(Modifier.fillMaxWidth(period.total.toFloat()/peak).fillMaxHeight().background(tint,RoundedCornerShape(8.dp)))
            }
        }
        if(recent.weeks==4 && prior.weeks==4) {
            val delta=recent.total-prior.total
            Text(when {
                delta==0L -> "Same recorded time in both periods"
                delta>0 -> trainingTime(delta)+" more than the prior four weeks"
                else -> trainingTime(-delta)+" less than the prior four weeks"
            },color=p.primary)
        } else Text("Gaps may reflect missing imports. Time differences appear when all eight weeks have sessions.",fontSize=12.sp,color=p.muted)
    }
    Text("Personal records",fontSize=21.sp,fontWeight=FontWeight.Bold)
    Text("All imported history · $sport",fontSize=13.sp,color=p.muted)
    if(records.isEmpty()) Text("No recorded sessions for this sport yet.")
    if(sport=="Overview") Text("Choose a sport above to see distance milestones.",color=p.muted)
    if(records.size>2) Text("Fastest uses full elapsed time, including pauses. Sessions must meet the target and finish within 2% above it.",color=p.muted,fontSize=12.sp)
    records.forEach { record ->
        val w=record.workout
        val distance=RunningMetrics.valid(w.distanceMeters)?.let { RunningMetrics.distance(it,miles) }
        Row(Modifier.fillMaxWidth().background(p.surface,RoundedCornerShape(20.dp)).clickable { open(w.id) }.padding(16.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(record.title,fontWeight=FontWeight.SemiBold)
                Text(if(record.distance)distance.orEmpty() else recordTime(w.end-w.start),
                    fontSize=26.sp,fontWeight=FontWeight.Bold,color=if(record.distance)p.warm else p.primary)
                Text(listOfNotNull(sportOf(w),if(record.distance)recordTime(w.end-w.start) else distance,
                    w.localDay(zone).format(fmt)).joinToString(" · "),color=p.muted,fontSize=12.sp)
            }
            Text("›",color=p.muted,fontSize=24.sp)
        }
    }
}
