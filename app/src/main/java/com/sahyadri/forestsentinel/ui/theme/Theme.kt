package com.sahyadri.forestsentinel.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ForestGreen  = Color(0xFF1B5E20)
val LightGreen   = Color(0xFF4CAF50)
val PaleGreen    = Color(0xFFA5D6A7)
val EarthBrown   = Color(0xFF5D4037)
val SandTan      = Color(0xFFD7CCC8)
val SurfaceLight = Color(0xFFF1F8E9)
val AlertFire    = Color(0xFFD32F2F)
val StatusSynced = Color(0xFF2E7D32)
val StatusPending= Color(0xFFF9A825)

private val Colors = lightColorScheme(
    primary          = ForestGreen,
    onPrimary        = Color.White,
    primaryContainer = PaleGreen,
    secondary        = EarthBrown,
    onSecondary      = Color.White,
    surface          = SurfaceLight,
    background       = SurfaceLight,
    error            = AlertFire
)

@Composable
fun AppTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, content = content)
