package com.garmincodex.app

import org.junit.Assert.*
import org.junit.Test
import java.time.*

class JourneyTest {
    private val date=LocalDate.of(2026,12,16)
    private val zone=ZoneId.of("Asia/Kolkata")
    private val now=date.atTime(19,0).atZone(zone).toInstant().toEpochMilli()
    private val day=ConnectedDay(date.toString(),steps=8000L,asleep=480)
    private val session=Workout("a","FIT","RUNNING","Run",now-60000,now,"")
    private val entry=JournalEntry(date.toString(),3,null,null,null,null,"")
    @Test fun duplicatesAndFutureDays() {
        val week=questWeek(date,listOf(day,day.copy(date=date.plusDays(1).toString())),listOf(session,session.copy(id="b")),
            listOf(entry,entry),PersonalGoals(),480,zone,now)
        assertEquals(DayOfWeek.MONDAY,week.first().date.dayOfWeek)
        assertEquals(30,week.sumOf { it.points })
        assertEquals(30,week[2].points)
        assertEquals(0,week[3].points)
    }
    @Test fun missingStepsCanUseCompletedSessions() {
        fun points(w:Workout)=questWeek(date,emptyList(),listOf(w),emptyList(),PersonalGoals(),480,zone,now)[2].points
        assertEquals(10,points(session))
        assertEquals(0,points(session.copy(end=now+1)))
        assertEquals(0,points(session.copy(start=now)))
    }
    @Test fun belowTargetIsPartial() {
        val d=questWeek(date,listOf(day.copy(steps=4000L,asleep=479)),emptyList(),emptyList(),PersonalGoals(),480,zone,now)[2]
        assertEquals(0,d.points)
        assertEquals(.5f,d.move,.001f)
    }
}
