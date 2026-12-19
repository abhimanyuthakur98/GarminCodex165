package com.garmincodex.app

import java.time.*
import kotlin.math.abs

internal fun sportOf(w:Workout)=when(w.type){
    "RUNNING","TREADMILL" -> "Running"
    "CYCLING","BIKING","INDOOR_CYCLING" -> "Cycling"
    "WALKING" -> "Walking"
    "STRENGTH","TRAINING","STRENGTH_TRAINING" -> "Strength"
    "SWIMMING" -> "Swimming"
    else -> if(w.type.startsWith("EXERCISE_")) "Other" else WorkoutAnalysis.title(w.type)
}
internal fun trainingTime(ms:Long):String {
    val m=ms/60000
    return when {ms in 1..59999 -> "<1 min";m<60 -> "$m min";else -> "${m/60}h ${m%60}m"}
}
internal fun Workout.localDay(zone:ZoneId)=Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
internal fun Workout.elapsedOn(date:LocalDate,zone:ZoneId):Long {
    val a=date.atStartOfDay(zone).toInstant().toEpochMilli()
    val b=date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    return (minOf(b,end)-maxOf(a,start)).coerceAtLeast(0)
}
internal fun trainingSessions(raw:List<Workout>,now:Long,combine:Boolean=true):List<Workout> {
    val sorted=raw.filter{it.start<it.end && it.end<=now}.distinctBy{it.id}.sortedBy{it.start}
    if(!combine)return sorted.asReversed()
    val paired=mutableSetOf<String>()
    val skip=mutableSetOf<String>()
    for((i,a) in sorted.withIndex()){
        if(a.id in paired)continue
        for(j in i+1 until sorted.size){
            val b=sorted[j]
            if(b.start-a.start>60000)break
            if(b.id in paired || a.type!=b.type || setOf(a.source,b.source)!=setOf("FIT","HEALTH_CONNECT"))continue
            if(abs(a.end-b.end)>60000 || minOf(a.end,b.end)-b.start<.95*maxOf(a.end-a.start,b.end-b.start))continue
            if(a.distanceMeters!=null && b.distanceMeters!=null && abs(a.distanceMeters-b.distanceMeters)>.05*maxOf(a.distanceMeters,b.distanceMeters))continue
            paired.add(a.id);paired.add(b.id)
            skip.add(if(a.source=="FIT")b.id else a.id)
            break
        }
    }
    return sorted.filterNot{it.id in skip}.asReversed()
}
