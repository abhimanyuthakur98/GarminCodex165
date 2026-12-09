package com.garmincodex.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal fun syncHeadline(sync:SyncState):String = when {
    sync.busy -> "Refreshing health data"
    sync.lastError.isNotBlank() -> "Refresh failed · saved data retained"
    sync.unavailable.isNotEmpty() -> "Some data could not refresh"
    sync.lastSync==0L -> "Ready to connect your health data"
    else -> "Health data imported"
}

@Composable internal fun SyncStatusStrip(sync:SyncState,onRetry:()->Unit,onConnection:()->Unit) {
    val p=LocalPulseStyle.current
    val problem=sync.lastError.isNotBlank() || sync.unavailable.isNotEmpty()
    Row(Modifier.fillMaxWidth().background(if(problem)p.warm.copy(alpha=.10f) else p.surface,RoundedCornerShape(18.dp)).padding(start=12.dp,end=4.dp,top=6.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
            Text(syncHeadline(sync),fontSize=12.sp,color=if(problem)p.warm else p.primary)
            Text(if(sync.lastSync>0) "Last import · "+Instant.ofEpochMilli(sync.lastSync).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM · HH:mm")) else "Connect through Health Connect",fontSize=10.sp,color=p.muted)
            if(sync.unavailable.isNotEmpty() && !sync.busy) Text("Some saved values may be older",fontSize=10.sp,color=p.muted)
        }
        if(problem) TextButton(onClick=onRetry,enabled=!sync.busy){Text("Retry")}
        else TextButton(onClick=onConnection,enabled=!sync.busy){Text(if(sync.lastSync==0L)"Connect" else "Details")}
    }
}
