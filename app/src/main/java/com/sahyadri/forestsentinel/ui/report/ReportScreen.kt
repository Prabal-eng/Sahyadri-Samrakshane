package com.sahyadri.forestsentinel.ui.report

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.sahyadri.forestsentinel.ui.theme.ForestGreen

private val TYPES = listOf("fire", "logging", "landslide", "wildlife")
private val LABELS = mapOf("fire" to "🔥 Fire", "logging" to "🪵 Logging",
    "landslide" to "⛰️ Landslide", "wildlife" to "🐘 Wildlife")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(vm: ReportViewModel, onBack: () -> Unit, onSubmitted: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val location by vm.location.collectAsState()

    var selectedType by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var camOk by remember { mutableStateOf(false) }
    var locOk by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        camOk = it[Manifest.permission.CAMERA] == true
        locOk = it[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }
    LaunchedEffect(Unit) {
        launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
    }
    LaunchedEffect(state) {
        if (state is ReportState.Ready) selectedType = (state as ReportState.Ready).label
        if (state is ReportState.Success) onSubmitted((state as ReportState.Success).id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Alert", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen)
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Camera ───────────────────────────────────────────────────
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(12.dp)) {
                    SectionLabel("1", "Capture Photo")
                    Spacer(Modifier.height(8.dp))
                    when (val s = state) {
                        is ReportState.Idle -> {
                            if (camOk)
                                CameraPreview(Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(8.dp)), vm::onPhoto)
                            else
                                Text("Camera permission required", color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall)
                        }
                        is ReportState.Classifying -> {
                            Box(Modifier.fillMaxWidth().height(100.dp), Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = ForestGreen)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Gemini is classifying…", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        is ReportState.Ready, is ReportState.Submitting -> {
                            Text("✓ Photo captured", color = ForestGreen,
                                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        else -> {}
                    }
                }
            }

            // ── GPS ──────────────────────────────────────────────────────
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(12.dp)) {
                    SectionLabel("2", "GPS Location")
                    Spacer(Modifier.height(8.dp))
                    if (location != null) {
                        Text("%.5f, %.5f".format(location!!.lat, location!!.lng),
                            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Accuracy: ±%.1f m".format(location!!.accuracy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.55f))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(14.dp), color = ForestGreen, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Acquiring GPS…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // ── Type + Notes ─────────────────────────────────────────────
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(12.dp)) {
                    SectionLabel("3", "Alert Details")
                    Spacer(Modifier.height(8.dp))
                    if (state is ReportState.Ready) {
                        val r = state as ReportState.Ready
                        SuggestionChip(
                            onClick = { selectedType = r.label },
                            label = { Text("AI: ${LABELS[r.label] ?: r.label} (${(r.confidence*100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall) },
                            icon = { Icon(Icons.Default.AutoAwesome, null, Modifier.size(14.dp)) }
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text("Alert Type", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.55f))
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TYPES.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(LABELS[t] ?: t, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth(), maxLines = 2
                    )
                }
            }

            // ── Submit ───────────────────────────────────────────────────
            val canSubmit = state is ReportState.Ready && selectedType.isNotBlank() && location != null
            Button(
                onClick = {
                    val r = state as? ReportState.Ready ?: return@Button
                    val loc = location ?: return@Button
                    vm.submit(selectedType, notes, r.photoPath, loc.lat, loc.lng, loc.accuracy, r.label, r.confidence)
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                if (state is ReportState.Submitting)
                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else
                    Text("Submit Alert", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }

            if (state is ReportState.Error)
                Text("Error: ${(state as ReportState.Error).msg}",
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SectionLabel(step: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(shape = RoundedCornerShape(50), color = ForestGreen, modifier = Modifier.size(24.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(step, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
