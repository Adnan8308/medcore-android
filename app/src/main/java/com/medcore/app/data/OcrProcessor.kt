package com.medcore.app.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

/**
 * On-device ML Kit OCR + SHA-256 duplicate fingerprint utility.
 * Runs fully offline after the bundled/downloaded ML Kit model is ready.
 */
object OcrProcessor {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun extractText(context: Context, uri: Uri): String {
        return runCatching {
            val image = InputImage.fromFilePath(context, uri)
            val result = recognizer.process(image).await()
            result.text.trim()
        }.getOrDefault("")
    }

    fun computeSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun computeTextHash(seed: String): String {
        return computeSha256(seed.toByteArray(Charsets.UTF_8))
    }
}
