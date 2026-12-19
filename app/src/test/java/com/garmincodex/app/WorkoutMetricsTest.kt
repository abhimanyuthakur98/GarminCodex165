package com.garmincodex.app
import org.junit.Assert.*
import org.junit.Test
class WorkoutMetricsTest {
    private val ride=Workout("ride","HEALTH_CONNECT","CYCLING","Ride",0,3600000,"",null,20000.0,originPackage="garmin")
    @Test fun intervalSafety(){
        val a=DistancePart(10,20,100.0)
        assertEquals(200.0,sessionDistance(listOf(a,a.copy(start=20,end=30)),10,30)!!,0.0)
        assertNull(sessionDistance(listOf(a,a),10,30))
        assertNull(sessionDistance(listOf(a),11,30))
        assertNull(sessionDistance(listOf(a.copy(meters=Double.NaN)),10,30))
        assertNull(sessionDistance(emptyList(),10,30))
    }
    @Test fun sportUnitsAndTiming(){
        assertEquals("36.0 km/h",workoutRate(ride,10.0,false))
        assertEquals("22.4 mph",workoutRate(ride,10.0,true))
        assertEquals("5:00 /km",workoutRate(ride.copy(type="RUNNING"),1000.0/300,false))
        assertEquals("1:40 /100 m",workoutRate(ride.copy(type="SWIMMING"),1.0,false))
        assertTrue(comparisonRate(ride,ride.copy(timerSeconds=3000.0),false).startsWith("Elapsed speed"))
        assertNull(RunningMetrics.comparable(ride,listOf(ride.copy(start=-3600000,end=0,originPackage="samsung"))))
    }
}
