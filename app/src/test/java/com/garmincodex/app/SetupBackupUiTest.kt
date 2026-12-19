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

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class,qualifiers="w360dp-h800dp-320dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SetupBackupUiTest {
    @get:Rule val compose=createComposeRule()
    @Test fun restoreRequiresConfirmationAndCanBeCancelled() {
        System.setProperty("roborazzi.test.record","true")
        var restored=0;var cancelled=0;var busy by mutableStateOf(false)
        val backup=SetupBackup(PersonalGoals(),DashboardPreferences(),"CUSTOM:EC245A",ActivitySource.GARMIN,false,480,190,55)
        compose.setContent{PulseTheme{SetupRestorePreview(backup,busy,{restored++;busy=true},{cancelled++})}}
        compose.runOnIdle{assertEquals(0,restored)}
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle{assertEquals(1,cancelled);assertEquals(0,restored)}
        compose.onNode(isDialog()).captureRoboImage("build/screenshots/setup-restore.png")
        compose.onNodeWithText("Restore setup").performClick()
        compose.onNodeWithText("Restoring…").assertIsNotEnabled()
        compose.runOnIdle{assertEquals(1,restored)}
    }
    @Test fun exportAndImportActionsRemainSeparate() {
        var exported=0;var imported=0
        compose.setContent{PulseTheme{Surface{SetupBackupCard(false,{exported++},{imported++})}}}
        compose.onNodeWithText("Export settings").performClick()
        compose.runOnIdle{assertEquals(1,exported);assertEquals(0,imported)}
        compose.onNodeWithText("Restore settings").performClick()
        compose.runOnIdle{assertEquals(1,imported)}
    }
}
