package com.sahyadri.forestsentinel.ui.education

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sahyadri.forestsentinel.ui.theme.ForestGreen

private data class Tip(val icon: String, val title: String, val body: String)

private val TIPS = listOf(
    Tip("🔥","Forest Fire Safety","Never light open fires near dry vegetation. Extinguish campfires fully with water. Report smoke early — it saves thousands of acres."),
    Tip("🐘","Wildlife Encounters","Keep 50 m distance from elephants and gaur. Stay silent, back away slowly. Never block their movement path."),
    Tip("⛰️","Landslide Warning Signs","Cracking sounds, muddy water, or tilting trees are early warnings. Move to high ground immediately and report the GPS location."),
    Tip("🪵","Illegal Logging","Record GPS and raise an alert. Do not confront poachers directly."),
    Tip("💧","Protect Water Sources","Report any industrial discharge or discolored water near streams in the Ghats."),
    Tip("📱","How This App Helps","Your reports reach forest department personnel within seconds of syncing via Firebase.")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Eco Knowledge", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen)
            )
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(TIPS) { tip ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tip.icon, style = MaterialTheme.typography.titleLarge)
                            Text(tip.title, style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(tip.body, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(0.8f))
                    }
                }
            }
        }
    }
}
