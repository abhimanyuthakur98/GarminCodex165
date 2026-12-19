package com.garmincodex.app
import java.time.*
import org.junit.Assert.*
import org.junit.Test

class TrainingWeekTest {
    val zone=ZoneId.of("America/New_York")
    val day=LocalDate.of(2026,3,8)
    val midnight=day.atStartOfDay(zone).toInstant().toEpochMilli()
    val run=Workout("a","FIT","RUNNING","Run",midnight-45000,midnight+45000,"",null)
    @Test fun midnightAndDaylightSaving(){
        assertEquals(45000L,run.elapsedOn(day,zone))
        assertEquals(45000L,run.elapsedOn(day.minusDays(1),zone))
        assertEquals(23*3600000L,run.copy(end=midnight+90000000).elapsedOn(day,zone))
    }
    @Test fun matchedSourcesKeepOriginalsAndDifferentSports(){
        val hc=run.copy(id="b",source="HEALTH_CONNECT")
        val bike=hc.copy(id="c",type="CYCLING")
        val raw=listOf(run,hc,bike)
        assertEquals(setOf("a","c"),trainingSessions(raw,midnight+60000).map{it.id}.toSet())
        assertEquals(3,trainingSessions(raw,midnight+60000,false).size)
        assertTrue(trainingSessions(raw,midnight).isEmpty())
        assertEquals(2,trainingSessions(listOf(run.copy(distanceMeters=500.0),hc.copy(distanceMeters=800.0)),midnight+60000).size)
    }
}
