package com.sahyadri.forestsentinel.ui.status

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.sahyadri.forestsentinel.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertStatusScreen(vm: AlertStatusViewModel, firebaseKey: String, onBack: () -> Unit) {
    LaunchedEffect(firebaseKey) { vm.listen(firebaseKey) }
    val status by vm.status.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alert Status", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen)
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {

            StatusRow(Icons.Default.Check, "Reported", "Alert received by the system",
                status in setOf("reported","verified","dispatched"), StatusSynced)
            StatusRow(Icons.Default.Verified, "Verified", "Confirmed by forest department",
                status in setOf("verified","dispatched"), Color(0xFF1565C0))
            StatusRow(Icons.Default.DirectionsRun, "Team Dispatched", "Response team deployed",
                status == "dispatched", StatusPending)

            Spacer(Modifier.height(4.dp))
            Card(Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(0.08f))) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Status updates live from forest department.",
                        style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(icon: ImageVector, label: String, desc: String, active: Boolean, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(shape = RoundedCornerShape(50),
            color = if (active) color else color.copy(0.15f),
            modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null,
                    tint = if (active) Color.White else color.copy(0.4f),
                    modifier = Modifier.size(22.dp))
            }
        }
        Column {
            Text(label, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                color = if (active) color else MaterialTheme.colorScheme.onSurface.copy(0.35f),
                style = MaterialTheme.typography.titleSmall)
            Text(desc, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(if (active) 0.65f else 0.35f))
        }
    }
}
