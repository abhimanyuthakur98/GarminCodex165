package com.garmincodex.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun SetupBackupCard(busy:Boolean,onExport:()->Unit,onImport:()->Unit) {
    JournalCard("BACKUP YOUR SETUP") {
        Text("Keep Pulse personal",fontSize=22.sp)
        Text("Save your colours, goals, Home layout, units and activity source. Choose a file to preview and restore later.",fontSize=13.sp,color=LocalPulseStyle.current.muted)
        Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Button(onClick=onExport,enabled=!busy,modifier=Modifier.fillMaxWidth()){Text("Export settings")}
            OutlinedButton(onClick=onImport,enabled=!busy,modifier=Modifier.fillMaxWidth()){Text("Restore settings")}
        }
        if(busy) Text("Working on your settings…",fontSize=12.sp)
        Text("Settings only · no health history or journal. Health permissions stay managed by Android.",fontSize=11.sp,color=LocalPulseStyle.current.muted)
    }
}

@Composable internal fun SetupRestorePreview(backup:SetupBackup,busy:Boolean,onRestore:()->Unit,onCancel:()->Unit) {
    AlertDialog(onDismissRequest={if(!busy)onCancel()},title={Text("Restore your setup?")},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("This replaces your current settings. Your health history and journal stay on this phone.")
            Text("Colour · ${PulseStyle.fromId(backup.colour).title}"+(if(backup.colour.startsWith("CUSTOM:"))" #${backup.colour.substringAfter(':')}" else ""))
            Text("Goals · ${backup.goals.steps} steps / ${backup.goals.activeCalories} active kcal")
            Text("Sleep · ${backup.sleepNeed/60}h ${backup.sleepNeed%60}m · wake %02d:%02d".format(backup.goals.wakeMinute/60,backup.goals.wakeMinute%60))
            Text("Heart-rate profile · max ${backup.maximumHr}, resting ${backup.restingHr} bpm")
            Text("Age · ${backup.goals.age?.toString() ?: "Not set"}")
            Text("Activity source · ${StepWindows.label(backup.source)}")
            Text("Distance · ${if(backup.miles)"Miles" else "Kilometres"}")
            Text("Home · "+backup.dashboard.homeOrder.filter{it !in backup.dashboard.homeHidden}.joinToString{DashboardPreferences.homeName(it)}.ifEmpty{"All cards hidden"})
            Text("Your source app must still share with Health Connect. Android permissions cannot be restored from this file.",fontSize=12.sp)
        }
    },confirmButton={TextButton(onClick=onRestore,enabled=!busy){Text(if(busy)"Restoring…" else "Restore setup")}},dismissButton={TextButton(onClick=onCancel,enabled=!busy){Text("Cancel")}})
}
