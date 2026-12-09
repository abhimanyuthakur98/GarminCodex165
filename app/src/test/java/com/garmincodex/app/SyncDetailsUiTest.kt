package com.garmincodex.app

import android.app.Application
import androidx.compose.material3.Surface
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
class SyncDetailsUiTest {
    @get:Rule val compose=createComposeRule()
    @Test fun retryStartsRefreshAndDisablesRepeatTap() {
        var calls=0
        var state by mutableStateOf(SyncState(lastSync=1,lastError="Failed"))
        compose.setContent{PulseTheme{Surface{SyncStatusStrip(state,{calls++;state=state.copy(busy=true)},{})}}}
        compose.onNodeWithText("Retry").performClick()
        compose.onNodeWithText("Refreshing health data").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsNotEnabled()
        compose.runOnIdle{assertEquals(1,calls)}
    }
    @Test fun detailsOfferRetryAndSourceConsistentPeriodSummary() {
        System.setProperty("roborazzi.test.record","true")
        val today=LocalDate.now()
        val day=ConnectedDay(today.toString(),steps=12000,activitySource=ActivitySource.GARMIN,updatedAt=System.currentTimeMillis())
        val yesterday=day.copy(date=today.minusDays(1).toString(),steps=8000)
        val other=day.copy(date=today.minusDays(2).toString(),steps=99000,activitySource="other")
        var retries=0
        compose.setContent{PulseTheme{MetricDetails("steps",day,PersonalGoals(),480,190,55,{},SyncState(lastError="Failed"),onSync={retries++},history=listOf(day,yesterday,other)) {}}}
        compose.onNodeWithText("Retry import").performScrollTo().performClick()
        compose.runOnIdle{assertEquals(1,retries)}
        compose.onNodeWithText("Week").performScrollTo().performClick()
        compose.onNodeWithText("Daily average · 2/7 days recorded").assertExists()
        compose.onRoot().captureRoboImage("build/screenshots/metric-summary.png")
    }
}
