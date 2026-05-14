package com.sahyadri.forestsentinel.ui.home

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
import com.sahyadri.forestsentinel.ui.theme.ForestGreen
import com.sahyadri.forestsentinel.ui.theme.LightGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: HomeViewModel,
    onReport: () -> Unit,
    onHistory: () -> Unit,
    onEducation: () -> Unit
) {
    val stats by vm.stats.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Sahyadri Samrakshane", color = Color.White, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge)
                        Text("Forest Sentinel", color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen)
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Modifier.weight(1f), "Total", stats.total.toString(), Icons.Default.Notifications)
                StatCard(Modifier.weight(1f), "Pending Sync", stats.pending.toString(), Icons.Default.CloudOff)
            }

            Button(
                onClick = onReport,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Icon(Icons.Default.AddAlert, null)
                Spacer(Modifier.width(8.dp))
                Text("Raise Ecological Alert", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f).height(50.dp)) {
                    Icon(Icons.Default.History, null, tint = ForestGreen)
                    Spacer(Modifier.width(6.dp))
                    Text("My Alerts", color = ForestGreen)
                }
                OutlinedButton(onClick = onEducation, modifier = Modifier.weight(1f).height(50.dp)) {
                    Icon(Icons.Default.Book, null, tint = ForestGreen)
                    Spacer(Modifier.width(6.dp))
                    Text("Learn", color = ForestGreen)
                }
            }

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightGreen.copy(alpha = 0.1f))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Alerts are saved offline and synced automatically when connected.",
                        style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(modifier, elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = ForestGreen, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        }
    }
}
