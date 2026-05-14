package com.sahyadri.forestsentinel.ui.report

import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.sahyadri.forestsentinel.ui.theme.ForestGreen
import java.io.File

@Composable
fun CameraPreview(modifier: Modifier = Modifier, onCaptured: (String) -> Unit) {
    val ctx = LocalContext.current
    val lco = LocalLifecycleOwner.current
    val future = remember { ProcessCameraProvider.getInstance(ctx) }
    var capturing by remember { mutableStateOf(false) }

    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
    }

    Box(modifier) {
        AndroidView(
            factory = { c ->
                PreviewView(c).also { pv ->
                    future.addListener({
                        try {
                            val cp = future.get()
                            val prev = Preview.Builder().build().apply { setSurfaceProvider(pv.surfaceProvider) }
                            cp.unbindAll()
                            cp.bindToLifecycle(lco, CameraSelector.DEFAULT_BACK_CAMERA, prev, imageCapture)
                        } catch (e: Exception) { Log.e("Camera", "Bind failed", e) }
                    }, ContextCompat.getMainExecutor(c))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        FloatingActionButton(
            onClick = {
                if (capturing) return@FloatingActionButton
                capturing = true
                val file = File(ctx.cacheDir, "alert_${System.currentTimeMillis()}.jpg")
                imageCapture.takePicture(
                    ImageCapture.OutputFileOptions.Builder(file).build(),
                    ContextCompat.getMainExecutor(ctx),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(o: ImageCapture.OutputFileResults) {
                            capturing = false; onCaptured(file.absolutePath)
                        }
                        override fun onError(e: ImageCaptureException) {
                            capturing = false; Log.e("Camera", "Capture error", e)
                        }
                    }
                )
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp).size(68.dp),
            shape = CircleShape,
            containerColor = ForestGreen
        ) {
            if (capturing) CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            else Icon(Icons.Default.Camera, null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
    }
}
