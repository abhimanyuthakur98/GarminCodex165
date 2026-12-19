package com.garmincodex.app

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class TrainingRecordsTest {
    private val run=Workout("run","FIT","RUNNING","Run",0,1800000,"",distanceMeters=5000.0)
    @Test fun exactBoundariesAndElapsedTime() {
        val rows=listOf(run,run.copy(id="short",distanceMeters=4999.9,end=1000),
            run.copy(id="long",distanceMeters=5100.1,end=2000),
            run.copy(id="edge",distanceMeters=5100.0,end=1600000),
            run.copy(id="paused",end=2000000,timerSeconds=1200.0),
            run.copy(id="ride",type="CYCLING",end=10000))
        val records=trainingRecords(rows,"Running")
        assertEquals(listOf("paused","long","edge"),records.map { it.workout.id })
        assertEquals(2,trainingRecords(rows,"Overview").size)
    }
    @Test fun missingOrInvalidDistances() {
        val rows=listOf(run.copy(distanceMeters=null),run.copy(distanceMeters=Double.NaN),run.copy(end=0))
        assertEquals("Longest session",trainingRecords(rows,"Running").single().title)
        assertTrue(trainingRecords(rows,"Strength").isEmpty())
    }
    @Test fun consistencyCountsActiveWeeksNotSessions() {
        val start=LocalDate.of(2026,1,5)
        val period=TrainingPeriod((0L..3L).map { TrainingBlock(start.plusWeeks(it),if(it==2L)emptyList() else listOf(run,run.copy(id="b"))) })
        assertEquals(3,period.weeks)
        assertEquals(6,period.sessions)
        assertEquals(10800000L,period.total)
    }
}
