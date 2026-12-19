package com.garmincodex.app

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import java.util.Locale

internal data class DistancePart(val start:Long,val end:Long,val meters:Double)
internal fun sessionDistance(parts:List<DistancePart>,start:Long,end:Long):Double? {
    val rows=parts.filter{it.start<end && it.end>start}.sortedBy{it.start}
    if(rows.isEmpty() || rows.any{it.start<start || it.end>end || it.end<=it.start || !it.meters.isFinite() || it.meters<0})return null
    if(rows.zipWithNext().any{(a,b)->a.end>b.start})return null
    return rows.sumOf{it.meters}.takeIf{it.isFinite()}
}
internal fun workoutRate(w:Workout,speed:Double?,miles:Boolean):String {
    if(speed==null || !speed.isFinite() || speed<0)return "—"
    if(sportOf(w)=="Cycling")return String.format(Locale.US,"%.1f %s",speed*3600/RunningMetrics.unitMeters(miles),if(miles)"mph" else "km/h")
    if(w.type in setOf("SWIMMING","OPEN_WATER")){
        if(speed==0.0)return "—"
        val seconds=(100/speed+.5).toInt()
        return "%d:%02d /100 m".format(Locale.US,seconds/60,seconds%60)
    }
    return RunningMetrics.pace(speed,miles)
}
internal fun comparisonRate(w:Workout,other:Workout,miles:Boolean):String {
    val timer=w.timerSeconds!=null && other.timerSeconds!=null
    fun rate(item:Workout)=workoutRate(item,RunningMetrics.speed(item.distanceMeters,if(timer)item.timerSeconds else (item.end-item.start)/1000.0),miles)
    return (if(timer)"Timer " else "Elapsed ")+(if(sportOf(w)=="Cycling")"speed" else "pace")+" · "+rate(w)+" vs "+rate(other)
}
@Composable internal fun WorkoutAccess(granted:Set<String>,request:()->Unit){
    val missing=HealthConnectSync.WORKOUT_METRICS-granted
    JournalCard("WORKOUT MEASUREMENTS"){
        Text(if(missing.isEmpty())"Distance and speed access enabled" else "Add distance and speed to your workouts",fontSize=16.sp)
        Text("Optional · charts depend on measurements shared by the recording app.",fontSize=12.sp,color=LocalPulseStyle.current.muted)
        if(missing.isNotEmpty())TextButton(onClick=request){Text("Allow workout measurements")}
    }
}
