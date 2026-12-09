package com.garmincodex.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

internal fun metricHistory(days:List<ConnectedDay>,metric:TrendMetric,source:String):List<ConnectedDay> =
    days.distinctBy{it.date}.filter { metric !in setOf(TrendMetric.STEPS,TrendMetric.CALORIES,TrendMetric.ENERGY) || it.activitySource==source }

internal data class MetricPeriod(val recorded:Int,val average:Double?,val goalDays:Int,val completedRecorded:Int)

internal fun metricPeriod(days:List<ConnectedDay>,metric:TrendMetric,end:LocalDate,period:Int,target:Double?,today:LocalDate=LocalDate.now()):MetricPeriod {
    val start=end.minusDays(period.coerceAtLeast(1)-1L)
    val records=days.distinctBy{it.date}.mapNotNull { day ->
        val date=runCatching{LocalDate.parse(day.date)}.getOrNull() ?: return@mapNotNull null
        val value=metric.value(day)?.takeIf{it.isFinite() && it>=0} ?: return@mapNotNull null
        if(date<start || date>end || date>today)null else date to value
    }
    val completed=records.filter{it.first<today}
    return MetricPeriod(records.size,records.map{it.second}.takeIf{it.isNotEmpty()}?.average(),completed.count{target!=null && target>0 && it.second>=target},completed.size)
}

@Composable internal fun MetricGoalSummary(days:List<ConnectedDay>,metric:TrendMetric,date:LocalDate,period:Int,goals:PersonalGoals,sleepNeed:Int) {
    val target=when(metric){TrendMetric.STEPS->goals.steps.toDouble();TrendMetric.CALORIES->goals.activeCalories.toDouble();TrendMetric.SLEEP->sleepNeed.toDouble();else->null}
    val p=LocalPulseStyle.current
    val summary=metricPeriod(days,metric,date,period,target)
    JournalCard(if(period==1)"DAILY GOAL" else "PERIOD AT A GLANCE") {
        if(period==1) {
            val value=summary.average
            Text(when {target==null->"Active goal unavailable for total energy";value==null->"Waiting for a shared record";value>=target->"Goal reached";else->"${metric.format(target-value)} to your goal"},fontSize=18.sp,fontWeight=FontWeight.SemiBold)
            if(target!=null && target>0 && value!=null) LinearProgressIndicator(progress={(value/target).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=p.primary,trackColor=p.surface)
            if(target!=null) Text("Target · ${metric.format(target)}",fontSize=12.sp,color=p.muted)
        } else {
            Text(metric.format(summary.average),fontSize=24.sp,fontWeight=FontWeight.Bold,color=p.primary)
            Text("Daily average · ${summary.recorded}/$period days recorded",fontSize=12.sp,color=p.muted)
            if(target!=null) Text("${summary.goalDays}/${summary.completedRecorded} completed recorded days reached your goal",fontSize=13.sp)
            Text("Missing days are excluded. Today may be partial and is excluded from goal-day counts.",fontSize=11.sp,color=p.muted)
            if(target!=null) Text("Uses your current target · ${metric.format(target)}",fontSize=11.sp,color=p.muted)
        }
    }
}
