package com.garmincodex.app
import android.app.Application
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class,qualifiers="w360dp-h800dp-320dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TodayUiTest {
    @get:Rule val compose=createComposeRule()
    @Test fun pullRefreshStartsOnceAndKeepsExistingContent() {
        var calls=0
        var syncing by mutableStateOf(false)
        compose.setContent { PulseTheme { PulseDashboard(listOf(previewDay(LocalDate.now().toString())),SyncState(busy=syncing),DashboardState(),"",null,480,190,55,{},{calls++;syncing=true},{},{},{},{_,_,_->},{},{},{}) } }
        compose.onNodeWithTag("refresh-surface").performTouchInput { swipeDown(startY=100f,endY=height*.85f,durationMillis=600) }
        compose.runOnIdle { assertEquals(1,calls) }
        compose.onNodeWithText("Daily activity").assertIsDisplayed()
        compose.onNodeWithTag("refresh-surface").performTouchInput { swipeDown(startY=100f,endY=height*.85f,durationMillis=600) }
        compose.runOnIdle { assertEquals(1,calls) }
    }
    @Test fun snapshotKeepsDetailsOptionalAndJournalFollowsSelectedDate() {
        System.setProperty("roborazzi.test.record","true")
        val today=LocalDate.now();val yesterday=today.minusDays(1).toString()
        var refresh=0
        compose.setContent { PulseTheme { PulseDashboard(listOf(previewDay(today.toString()),previewDay(yesterday)),SyncState(lastSync=System.currentTimeMillis()),DashboardState(),"",null,480,190,55,{},{refresh++},{},{},{},{_,_,_->},{},{},{}) } }
        compose.onNodeWithContentDescription("Pulse 165").assertIsDisplayed()
        compose.onNodeWithText("PULSE / 165").assertDoesNotExist()
        compose.onNodeWithText("Health data imported").assertDoesNotExist()
        compose.onNodeWithContentDescription("Steps on $yesterday, 8642").performClick()
        compose.onNodeWithText("Open day ↗").performClick()
        compose.onNodeWithText(today.minusDays(1).format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy")),substring=true).assertExists()
        compose.onNodeWithText("Today").performClick()
        compose.onNodeWithContentDescription("Sync health data").performClick()
        compose.runOnIdle{assertEquals(1,refresh)}
        compose.onNodeWithText("YOUR MORNING BRIEFING").assertDoesNotExist()
        compose.onNodeWithText("Daily activity").assertIsDisplayed()
        compose.onRoot().captureRoboImage("build/screenshots/today-snapshot.png")
        compose.onNode(hasClickAction() and hasText(today.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy")),substring=true)).performClick()
        compose.onNodeWithContentDescription("Next day").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Previous day").performClick()
        compose.onNodeWithContentDescription("Next day").assertIsEnabled()
        compose.onNodeWithContentDescription("Journal").performClick()
        compose.onNodeWithText(yesterday).performScrollTo().assertIsDisplayed()
    }
    @Test fun emptySnapshotOffersConnectionWithoutFakeMetrics() {
        compose.setContent {PulseTheme {PulseDashboard(emptyList(),SyncState(message="Health access changed. Grant permissions and sync again."),DashboardState(),"",null,480,190,55,{},{},{},{},{},{_,_,_->},{},{},{})}}
        compose.onNodeWithText("Sync needs attention · review connection ›").assertIsDisplayed()
        compose.onNodeWithText("Your day starts here").assertIsDisplayed()
        compose.onNodeWithText("Daily activity").assertDoesNotExist()
        compose.onNodeWithText("Connect device ›").performClick()
        compose.onNodeWithText("Connect Health Connect").performScrollTo().assertIsDisplayed()
    }
}
