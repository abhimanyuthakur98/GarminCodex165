package com.garmincodex.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class DailyStoryTest {
    @Test fun contextualSummaryUsesRecordedValues() {
        val date=LocalDate.of(2026,12,15)
        val day=ConnectedDay(date.toString(),steps=9000L,activeCalories=501.0,asleep=455)
        val history=(1L..3L).map { day.copy(date=date.minusDays(it).toString(),asleep=430) }
        fun at(hour:Int)=dayStory(day,history,PersonalGoals(),SyncState(),date.atTime(hour,0))
        assertTrue(at(8).contains("25 min above"))
        assertEquals("Both activity goals reached",at(13))
        assertTrue(at(19).contains("4 of"))
        assertTrue(dayStory(day,history,PersonalGoals(),SyncState(lastError="error"),date.atTime(9,0)).contains("review"))
    }
    @Test fun axesRespectTotalsAndSmallDifferences() {
        assertEquals(0.0,plotLimits(listOf(9000.0),true).first,0.0)
        val (low,high)=plotLimits(listOf(61.0,63.0),false)
        assertTrue(low>50 && low<61 && high>63)
        assertTrue(plotLimits(emptyList(),true).second>0)
    }
}
