package com.garmincodex.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.android.ext.android.get

class MainActivity : ComponentActivity() {
    private lateinit var vm: DashboardViewModel
    private var foregroundRequest by mutableIntStateOf(0)
    private var foregroundDate by mutableStateOf(java.time.LocalDate.now().toString())
    private val uiMessage = mutableStateOf<String?>(null)
    private val choosing = mutableStateOf(false)
    private var setupBusy by mutableStateOf(false)
    private var setupPreview by mutableStateOf<SetupBackup?>(null)
    private var exportText:String?=null
    private val setupWriter=registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val text=exportText;exportText=null
        if(uri!=null && text!=null) setupTask("Could not export settings. Choose another location and retry.") {
            withContext(Dispatchers.IO) { contentResolver.openOutputStream(uri,"wt")?.use{it.write(text.toByteArray(Charsets.UTF_8))} ?: error("Cannot open destination") }
            uiMessage.value="Settings exported"
        }
    }
    private val setupReader=registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) setupTask("Could not read this backup. Choose a valid Pulse settings file.") {
            setupPreview=withContext(Dispatchers.IO) { contentResolver.openInputStream(uri)?.use{SetupBackup.read(it)} ?: error("Cannot read file") }
        }
    }
    private fun setupTask(failure:String,action:suspend ()->Unit) {
        if(setupBusy)return
        setupBusy=true
        lifecycleScope.launch {
            try { action() } catch(e:CancellationException){throw e} catch(_:Exception){uiMessage.value=failure} finally{setupBusy=false}
        }
    }
    private fun exportSettings() {
        exportText=vm.sync.exportSetup().encode()
        setupWriter.launch("Pulse-settings-${java.time.LocalDate.now()}.json")
    }
    private fun restoreSettings() {
        val value=setupPreview ?: return
        setupTask("Settings could not be restored. Your backup file is unchanged.") {
            withContext(Dispatchers.IO){vm.sync.restoreSetup(value)}
            setupPreview=null
            uiMessage.value="Setup restored. Refreshing shared health data…"
            vm.refresh(fullHistory=true)
        }
    }
    private val workoutPermissions=registerForActivityResult(PermissionController.createRequestPermissionResultContract()){granted->
        uiMessage.value=if(granted.isEmpty())"Workouts remain available without extra measurements." else "Refreshing workout measurements…"
        vm.refreshWorkoutMetrics()
    }
    private val healthPermissions = registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { vm.refresh() }
    private val blePermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) { choosing.value = true; vm.scan() }
        else uiMessage.value = "Allow Nearby devices for optional live HR. Daily sync does not need Bluetooth permissions."
    }
    private val fitPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri != null) vm.importFit {
            contentResolver.openInputStream(uri)?.use { input ->
                val output=java.io.ByteArrayOutputStream(); val buffer=ByteArray(8192)
                while(true) { val n=input.read(buffer); if(n<0) break; require(output.size()+n<=FitWorkoutReader.MAX_BYTES) { "File exceeds 10 MB." }; output.write(buffer,0,n) }
                output.toByteArray()
            } ?: error("File cannot be opened.")
        }
    }
    private var pendingReminder = JournalReminder()
    private var reminderState = mutableStateOf(JournalReminder())
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if(granted) setJournalReminder(pendingReminder) else uiMessage.value="Reminder is off. Allow notifications in Android settings to enable it."
    }
    private fun setJournalReminder(value:JournalReminder) {
        if(value.enabled && Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
            pendingReminder=value; notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);return
        }
        JournalNotifications.save(this,value);reminderState.value=value
    }
    private fun open(intent: Intent) { try { startActivity(intent) } catch (_: Exception) { uiMessage.value = "This app or settings screen is unavailable on your phone." } }
    private fun chooseDeviceApp() {
        val apps = listOf("Samsung Health" to "com.sec.android.app.shealth", "Garmin Connect" to "com.garmin.android.apps.connectmobile", "Fitbit" to "com.fitbit.FitbitMobile", "Google Fit" to "com.google.android.apps.fitness")
            .mapNotNull { (name, pkg) -> packageManager.getLaunchIntentForPackage(pkg)?.let { name to it } }
        val options = apps + ("Other apps / Health Connect settings" to Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS))
        android.app.AlertDialog.Builder(this).setTitle("Sync in your device app")
            .setItems(options.map { it.first }.toTypedArray()) { _, index -> open(options[index].second) }
            .setNegativeButton("Cancel", null).show()
    }
    private fun connectHealth() {
        if (vm.sync.availability() == HealthConnectClient.SDK_AVAILABLE) healthPermissions.launch(HealthConnectSync.READ_PERMISSIONS)
        else open(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata")))
    }
    override fun onResume() {
        super.onResume()
        foregroundDate=java.time.LocalDate.now().toString()
        foregroundRequest++
        if (::vm.isInitialized) vm.refreshCurrentDay()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge(); reminderState.value=JournalNotifications.read(this)
        exportText=savedInstanceState?.getString("setupExport")
        setupPreview=savedInstanceState?.getString("setupPreview")?.let{runCatching{SetupBackup.decode(it)}.getOrNull()}
        vm = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST") override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = get<DashboardViewModel>() as T
        })[DashboardViewModel::class.java]
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { delay(600000); vm.refresh() } } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while(true) {
                delay(30000)
                val today=java.time.LocalDate.now().toString()
                if(today!=foregroundDate) { foregroundDate=today;foregroundRequest++;vm.refreshCurrentDay() }
            }
        } }
        setContent {
            val appearance by vm.sync.appearance.collectAsStateWithLifecycle()
            val dashboardPreferences by vm.sync.dashboardPreferences.collectAsStateWithLifecycle()
            val workouts by vm.workouts.collectAsStateWithLifecycle()
            val checkIns by vm.checkIns.collectAsStateWithLifecycle()
            val workoutMessage by vm.workoutMessage.collectAsStateWithLifecycle()
            val importingFit by vm.importingFit.collectAsStateWithLifecycle()
            val journal by vm.journal.collectAsStateWithLifecycle()
            val habits by vm.habits.collectAsStateWithLifecycle()
            val miles by vm.sync.distanceMiles.collectAsStateWithLifecycle()
            val goals by vm.sync.goals.collectAsStateWithLifecycle()
            val savedHealth by vm.connected.collectAsStateWithLifecycle()
            val days=savedHealth.days
            val sync by vm.syncStatus.collectAsStateWithLifecycle()
            val live by vm.state.collectAsStateWithLifecycle()
            val connection by vm.connection.collectAsStateWithLifecycle()
            val watches by vm.devices.collectAsStateWithLifecycle()
            PulseTheme(style=appearance) {
                setupPreview?.let { SetupRestorePreview(it,setupBusy,::restoreSettings,{setupPreview=null}) }
                PulseDashboard(days, sync, live, connection, uiMessage.value, vm.sync.sleepNeed, vm.sync.maximumHr, vm.sync.restingHr,
                    onWorkoutMetrics={if(vm.sync.availability()==HealthConnectClient.SDK_AVAILABLE)workoutPermissions.launch(HealthConnectSync.WORKOUT_METRICS) else connectHealth()},
                    onConnect = ::connectHealth, onSync = { vm.refresh { success -> uiMessage.value=if(success && vm.sync.status.value.message.startsWith("Imported ")) "Health data refreshed" else vm.sync.status.value.message } },
                    onHealthSettings = { open(Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)) },
                    onSourceApp = ::chooseDeviceApp,
                    onBackground = { if (vm.sync.backgroundSupported()) healthPermissions.launch(setOf(HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND)) else uiMessage.value = "Background access unavailable. Sync works when Pulse is open." },
                    onProfile = { n, m, r -> vm.sync.saveProfile(n, m, r); vm.refresh() }, onClear = { vm.clearImported() },
                    onLive = { stopService(Intent(this, TrackingService::class.java)); blePermissions.launch(if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT) else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)) },
                    onStop = { vm.stop(); stopService(Intent(this, TrackingService::class.java)) },
                    goals = goals, onGoals = { vm.sync.saveGoals(it) }, preferences = if(intent.getBooleanExtra("openJournal",false)) dashboardPreferences.copy(startPage=5) else if(intent.getBooleanExtra("openToday",false)) dashboardPreferences.copy(startPage=0) else dashboardPreferences, onPreferences = { vm.sync.saveDashboard(it) }, workouts = workouts, checkIns = checkIns, onCheckIn = vm::saveCheckIn, onImportFit = { fitPicker.launch(arrayOf("*/*")) }, onRemoveWorkout = vm::removeWorkout, workoutMessage = workoutMessage, importingFit = importingFit, journal = journal, habits = habits, onJournal = vm::saveJournal, onHabit = vm::saveHabit, onDeleteJournal = vm::deleteJournal, onClearJournal = vm::clearJournal, reminder = reminderState.value, onReminder = ::setJournalReminder, miles = miles, onMiles = vm.sync::saveDistanceMiles, onDismissMessage = {uiMessage.value=null}, onStepSource = { vm.sync.saveStepSource(it); vm.refresh() }, appearance=appearance, onAppearance=vm.sync::saveAppearance, onHistorySync={vm.refresh(fullHistory=true)},foregroundRequest=foregroundRequest,foregroundDate=foregroundDate,cacheLoading=!savedHealth.loaded,setupBusy=setupBusy,onExportSetup=::exportSettings,onImportSetup={setupReader.launch(arrayOf("application/json","text/plain","application/octet-stream"))})
                if (choosing.value) WatchDialog(watches, connection, { choosing.value = false }, { vm.scan() }) {
                    vm.select(it); choosing.value = false
                    try { ContextCompat.startForegroundService(this, Intent(this, TrackingService::class.java)) }
                    catch (e: Exception) { uiMessage.value = "Live session could not start: ${e.javaClass.simpleName}" }
                }
            }
        }
    }
    override fun onSaveInstanceState(outState:Bundle) {
        exportText?.let{outState.putString("setupExport",it)}
        setupPreview?.let{outState.putString("setupPreview",it.encode())}
        super.onSaveInstanceState(outState)
    }
}
class PrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { PulseTheme { PrivacyScreen { finish() } } } }
}
