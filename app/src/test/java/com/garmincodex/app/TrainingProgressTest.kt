package com.garmincodex.app

import java.time.*
import org.junit.Assert.*
import org.junit.Test

class TrainingProgressTest {
    private val zone=ZoneId.of("Asia/Kolkata")
    private val monday=LocalDate.of(2026,1,5)
    private val ms=monday.atStartOfDay(zone).toInstant().toEpochMilli()
    private val run=Workout("r","FIT","RUNNING","Run",ms,ms+60000,"",null).copy(distanceMeters=250.0)

    @Test fun weeksAcrossYearAndMidnight() {
        val late=run.copy(id="late",start=ms-1)
        val old=run.copy(id="old",start=ms-56L*86400000,end=ms-55L*86400000)
        val blocks=trainingBlocks(listOf(run,late,old),monday,zone,"Overview")
        assertEquals(8,blocks.size)
        assertEquals(60001L,blocks[6].duration)
        assertEquals(listOf(run),blocks.last().workouts)
        assertEquals(2,blocks.sumOf { it.workouts.size })
    }

    @Test fun partialAndUnknownDistance() {
        val bike=run.copy(type="CYCLING",id="b",distanceMeters=null)
        val list=listOf(run,bike)
        val block=trainingBlocks(list,monday,zone,"Overview").last()
        assertEquals(1,block.missing)
        assertEquals(250.0,block.meters!!,0.01)
        assertNull(trainingBlocks(list,monday,zone,"Cycling").last().meters)
        assertEquals(0,trainingBlocks(list,monday,zone,"Running").last().missing)
    }
}
