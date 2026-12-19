package com.garmincodex.app

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w320dp-h740dp-320dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MotionUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun metricWindowOpensAndClosesOnTheAnimationClock() {
        var open by mutableStateOf(true)
        val source=androidx.compose.ui.geometry.Rect(10f,100f,120f,220f)
        val size=androidx.compose.ui.geometry.Size(320f,740f)
        assertEquals(source,expansionRect(source,size,0f))
        assertEquals(androidx.compose.ui.geometry.Rect(0f,0f,320f,740f),expansionRect(source,size,1f))
        assertEquals(5f,expansionRect(source,size,.5f).left,0.01f)
        compose.mainClock.autoAdvance=false
        compose.setContent { PulseTheme {
            if(open)MetricWindow("steps",source,{open=false}) { close ->
                androidx.compose.material3.Button(onClick=close){androidx.compose.material3.Text("Close view")}
            }
        } }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithText("Close view").performClick()
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithText("Close view").assertExists()
        compose.mainClock.advanceTimeBy(400)
        compose.onNodeWithText("Close view").assertDoesNotExist()
        compose.mainClock.autoAdvance=true
    }
    @Test fun questLinksToSelectedJournalDay() {
        System.setProperty("roborazzi.test.record","true")
        val today=java.time.LocalDate.now()
        val day=previewDay(today.toString())
        compose.setContent { PulseTheme {
            PulseDashboard(listOf(day),SyncState(lastSync=1),DashboardState(),"",null,480,190,55,{},{},{},{},{},{_,_,_->},{},{},{})
        } }
        compose.onNodeWithContentDescription("Weekly quest").performClick()
        compose.onNodeWithText("WEEKLY QUEST").assertIsDisplayed()
        compose.onNode(isDialog()).captureRoboImage("build/screenshots/weekly-quest.png")
        compose.onNodeWithText("Reflect").performScrollTo().performClick()
        compose.onNodeWithText(today.toString()).assertExists()
    }
    @Test fun narrowRingsAndMissingActiveEnergy() {
        System.setProperty("roborazzi.test.record", "true")
        var requested = false
        compose.setContent { PulseTheme {
            Row(Modifier.fillMaxWidth().padding(12.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoalRingCard("Steps", 10911.0, 10000, Lime, Modifier.weight(1f).fillMaxHeight(), {}, {})
                GoalRingCard("Calories", null, 350, Orange, Modifier.weight(1f).fillMaxHeight(), {}, {}, 2185.0, { requested = true })
            }
        } }
        compose.onNodeWithText("10,911").assertIsDisplayed()
        compose.onNodeWithText("2185 kcal total").assertIsDisplayed()
        compose.onNodeWithText("Check access").performClick()
        compose.runOnIdle { assertTrue(requested) }
        compose.onRoot().captureRoboImage("build/screenshots/narrow-rings.png")
    }
    @Test fun dockLabelsFitAndAllDestinationsRespond() {
        System.setProperty("roborazzi.test.record", "true")
        var selected by mutableIntStateOf(0)
        compose.setContent { PulseTheme { PulseDock(selected) { selected=it } } }
        listOf(0 to "Today",4 to "Workouts",1 to "Trends",5 to "Journal").forEach { (i,label) ->
            compose.onNodeWithText(label).assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals(i,selected) }
        }
        compose.onRoot().captureRoboImage("build/screenshots/dock-320dp.png")
    }
    @Test fun journalHeaderFitsAndResponds() {
        System.setProperty("roborazzi.test.record","true")
        var opened=false
        compose.setContent { PulseTheme { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            androidx.compose.material3.Text("PULSE / 165",fontSize=16.sp)
            JournalAction(false){opened=true}
            androidx.compose.material3.TextButton({}){androidx.compose.material3.Text("SYNC")}
        } } }
        compose.onNodeWithContentDescription("Journal").assertIsDisplayed().performClick()
        compose.runOnIdle{assertTrue(opened)}
        compose.onRoot().captureRoboImage("build/screenshots/journal-header-320dp.png")
    }
    @Test fun entranceAdvancesThenSettles() {
        compose.mainClock.autoAdvance = false
        var progress = -1f
        compose.setContent { progress = chartEntrance() }
        compose.mainClock.advanceTimeBy(32)
        assertTrue(progress < .1f)
        compose.mainClock.advanceTimeBy(500)
        assertTrue(progress > .1f && progress < 1f)
        compose.mainClock.advanceTimeBy(1000)
        assertEquals(1f, progress, .001f)
    }
}
