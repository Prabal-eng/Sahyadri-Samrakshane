package com.sahyadri.forestsentinel.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.sahyadri.forestsentinel.data.local.AlertEntity
import com.sahyadri.forestsentinel.data.local.SyncStatus
import com.sahyadri.forestsentinel.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(vm: HistoryViewModel, onBack: () -> Unit, onAlert: (String) -> Unit) {
    val alerts by vm.alerts.collectAsState()
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val labels = mapOf("fire" to "🔥 Fire", "logging" to "🪵 Logging",
        "landslide" to "⛰️ Landslide", "wildlife" to "🐘 Wildlife")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Alerts", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen)
            )
        }
    ) { pad ->
        if (alerts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Notifications, null, tint = ForestGreen.copy(0.3f), modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No alerts yet", color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(pad),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(alerts) { a ->
                    AlertRow(a, fmt, labels) { onAlert(a.firebaseKey ?: a.id) }
                }
            }
        }
    }
}

@Composable
private fun AlertRow(
    a: AlertEntity,
    fmt: SimpleDateFormat,
    labels: Map<String, String>,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(labels[a.alertType] ?: a.alertType,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    val (badge, color) = when (a.syncStatus) {
                        SyncStatus.SYNCED -> "✓ Synced" to StatusSynced
                        SyncStatus.PENDING -> "⚡ Queued" to StatusPending
                        SyncStatus.FAILED -> "✗ Failed" to AlertFire
                    }
                    Surface(shape = RoundedCornerShape(50), color = color.copy(0.15f)) {
                        Text(badge, Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            style = MaterialTheme.typography.labelSmall, color = color)
                    }
                }
                Text(fmt.format(Date(a.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
            }
            Icon(Icons.Default.ChevronRight, null, tint = ForestGreen)
        }
    }
}
