package com.garmincodex.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class MetricSummaryTest {
    private val today=LocalDate.of(2026,12,9)
    @Test fun sourceFilterPreservesSleepButDoesNotMixActivity() {
        val garmin=ConnectedDay(today.toString(),steps=12000,asleep=480,activitySource=ActivitySource.GARMIN)
        val samsung=garmin.copy(date=today.minusDays(1).toString(),activitySource="samsung",steps=9000)
        assertEquals(listOf(garmin),metricHistory(listOf(garmin,samsung),TrendMetric.STEPS,ActivitySource.GARMIN))
        assertEquals(2,metricHistory(listOf(garmin,samsung),TrendMetric.SLEEP,ActivitySource.GARMIN).size)
    }
    @Test fun periodExcludesMissingDuplicatesInvalidAndFutureValuesButKeepsZero() {
        val current=ConnectedDay(today.toString(),activeCalories=500.0)
        val yesterday=current.copy(date=today.minusDays(1).toString(),activeCalories=600.0)
        val zero=current.copy(date=today.minusDays(2).toString(),activeCalories=0.0)
        val invalid=current.copy(date=today.minusDays(3).toString(),activeCalories=Double.NaN)
        val future=current.copy(date=today.plusDays(1).toString(),activeCalories=9000.0)
        val result=metricPeriod(listOf(current,yesterday,yesterday,zero,invalid,future),TrendMetric.CALORIES,today,7,500.0,today)
        assertEquals(3,result.recorded)
        assertEquals(1100.0/3,result.average!!,.001)
        assertEquals(2,result.completedRecorded)
        assertEquals(1,result.goalDays)
    }
    @Test fun totalEnergyDoesNotCountAnActiveGoalAndEmptyIsNotZero() {
        val day=ConnectedDay(today.minusDays(1).toString(),calories=2300.0)
        assertEquals(0,metricPeriod(listOf(day),TrendMetric.ENERGY,today,7,null,today).goalDays)
        assertNull(metricPeriod(emptyList(),TrendMetric.STEPS,today,7,10000.0,today).average)
    }
    @Test fun refreshStatusPrioritisesInProgressThenFailureThenPartial() {
        assertEquals("Refreshing health data",syncHeadline(SyncState(busy=true,lastError="error")))
        assertEquals("Refresh failed · saved data retained",syncHeadline(SyncState(lastError="error",lastSync=1)))
        assertEquals("Some data could not refresh",syncHeadline(SyncState(unavailable=setOf("daily steps"),lastSync=1)))
    }
}
