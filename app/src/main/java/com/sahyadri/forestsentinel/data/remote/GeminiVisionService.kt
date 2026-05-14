package com.sahyadri.forestsentinel.data.remote

import android.graphics.BitmapFactory
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.sahyadri.forestsentinel.BuildConfig

data class GeminiResult(val label: String, val confidence: Float)

class GeminiVisionService {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun classify(photoPath: String): GeminiResult {
        val bmp = BitmapFactory.decodeFile(photoPath) ?: return GeminiResult("unknown", 0f)
        return try {
            val response = model.generateContent(content {
                image(bmp)
                text(
                    "You are an ecological threat classifier.\n" +
                    "Analyze the photo and reply in EXACTLY this format:\n" +
                    "LABEL: <fire|logging|landslide|wildlife|unknown>\n" +
                    "CONFIDENCE: <0.0 to 1.0>"
                )
            })
            parse(response.text ?: "")
        } catch (e: Exception) {
            GeminiResult("unknown", 0f)
        }
    }

    private fun parse(text: String): GeminiResult {
        val label = text.lines()
            .firstOrNull { it.startsWith("LABEL:") }
            ?.substringAfter("LABEL:")?.trim()?.lowercase() ?: "unknown"
        val conf = text.lines()
            .firstOrNull { it.startsWith("CONFIDENCE:") }
            ?.substringAfter("CONFIDENCE:")?.trim()?.toFloatOrNull() ?: 0f
        val valid = setOf("fire", "logging", "landslide", "wildlife")
        return GeminiResult(if (label in valid) label else "unknown", conf.coerceIn(0f, 1f))
    }
}
