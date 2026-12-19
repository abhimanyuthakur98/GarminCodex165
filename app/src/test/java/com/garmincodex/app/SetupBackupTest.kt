package com.garmincodex.app

import android.app.Application
import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class SetupBackupTest {
    private fun backup()=SetupBackup(PersonalGoals(11000,650,32,450),DashboardPreferences(homeOrder=DashboardPreferences.HOME_CARDS.reversed(),homeHidden=setOf("hrv")),"CUSTOM:EC245A","com.sec.android.app.shealth",true,510,195,52)
    @Test fun roundTripKeepsCustomColourGoalsAndLayout() {
        val original=backup()
        assertEquals(original,SetupBackup.read(original.encode().byteInputStream()))
        assertEquals(null,SetupBackup.decode(original.copy(goals=original.goals.copy(age=null),source="").encode()).goals.age)
        assertFalse(original.encode().contains("lastSync"))
    }
    @Test fun invalidFilesAreRejectedBeforeRestore() {
        val base=backup().encode()
        val invalid=listOf(
            JSONObject(base).put("version",2).toString(),
            JSONObject(base).put("colour","unknown").toString(),
            JSONObject(base).put("miles","true").toString(),
            JSONObject(base).put("maximumHr",20).toString(),
            JSONObject(base).put("sleepNeed",480.5).toString(),
            JSONObject(base).apply{getJSONObject("goals").put("steps",-1)}.toString(),
            JSONObject(base).apply{getJSONObject("layout").getJSONArray("homeOrder").put("unknown")}.toString(),
            base+" trailing content","{}"
        )
        invalid.forEach { assertTrue("Must reject invalid backup",runCatching{SetupBackup.decode(it)}.isFailure) }
        assertTrue(runCatching{SetupBackup.read(ByteArray(SetupBackup.MAX_BYTES+1){32}.inputStream())}.isFailure)
    }
    @Test fun restoredSettingsSurviveRestartWithoutChangingImportPermissionsOrHistory()=runBlocking {
        val context:Context=RuntimeEnvironment.getApplication()
        val prefs=context.getSharedPreferences("health_sync",Context.MODE_PRIVATE)
        prefs.edit().clear().putLong("lastSync",123L).putLong("lastFullSync",123L).commit()
        val db=Room.inMemoryDatabaseBuilder(context,PulseDatabase::class.java).allowMainThreadQueries().build()
        try {
            val recorded=ConnectedDay("2026-12-10",steps=12000,activitySource=ActivitySource.GARMIN)
            db.days().putConnected(listOf(recorded))
            val sync=HealthConnectSync(context,db.days())
            val value=backup()
            sync.restoreSetup(value)
            assertEquals(value,sync.exportSetup())
            assertEquals(value,HealthConnectSync(context,db.days()).exportSetup())
            assertEquals(123L,prefs.getLong("lastSync",0))
            assertFalse(prefs.contains("lastFullSync"))
            assertTrue(sync.status.value.granted.isEmpty())
            assertEquals(recorded,db.days().day(recorded.date))
            assertTrue(runCatching{sync.restoreSetup(value.copy(sleepNeed=1))}.isFailure)
            assertEquals(value,sync.exportSetup())
        } finally {db.close();prefs.edit().clear().commit()}
    }
    @Test fun edgeScrollingAcceleratesAndStopsInTheMiddle() {
        assertEquals(0f,arrangeScrollSpeed(300f,600f,60f,720f),0f)
        assertEquals(-180f,arrangeScrollSpeed(30f,600f,60f,720f),.01f)
        assertEquals(720f,arrangeScrollSpeed(650f,600f,60f,720f),.01f)
        assertEquals(-720f,arrangeScrollSpeed(-20f,600f,60f,720f),.01f)
    }
}
