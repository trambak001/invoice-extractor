package com.example.invoiceextractor.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.net.toUri
import com.google.firebase.ml.vision.FirebaseVision
import com.google.firebase.ml.vision.common.FirebaseVisionImage
import com.google.firebase.ml.vision.text.FirebaseVisionText
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * FirebaseOCRService handles text recognition using Google Firebase ML Kit.
 * Provides high-accuracy OCR for invoice images.
 * Requires Firebase setup and internet connection.
 */
class FirebaseOCRService @Inject constructor(
    private val context: Context
) {

    private val vision: FirebaseVision = FirebaseVision.getInstance()

    /**
     * Recognizes text from an image URI using Firebase Cloud Vision API.
     *
     * @param imageUri URI of the image to process
     * @return FirebaseVisionText containing extracted text and metadata
     * @throws IOException if image cannot be loaded
     * @throws Exception if Firebase processing fails
     */
    suspend fun recognizeText(imageUri: Uri): FirebaseVisionText {
        return suspendCancellableCoroutine { continuation ->
            try {
                // Load bitmap from URI
                val bitmap = android.provider.MediaStore.Images.Media.getBitmap(
                    context.contentResolver,
                    imageUri
                )

                val image = FirebaseVisionImage.fromBitmap(bitmap)

                // Use on-device text recognizer for faster processing
                vision.onDeviceTextRecognizer
                    .processImage(image)
                    .addOnSuccessListener { text ->
                        continuation.resume(text)
                    }
                    .addOnFailureListener { e ->
                        continuation.resumeWithException(e)
                    }

            } catch (e: Exception) {
                continuation.resumeWithException(IOException("Failed to load image: ${e.message}", e))
            }
        }
    }

    /**
     * Extracts confidence score and text structure from OCR result.
     * Returns hierarchical text information (blocks, lines, elements).
     *
     * @param result FirebaseVisionText result from OCR
     * @return Map containing structured OCR data with confidence scores
     */
    fun extractStructuredData(result: FirebaseVisionText): Map<String, Any> {
        val blocks = mutableListOf<Map<String, Any>>()

        for (block in result.textBlocks) {
            val lines = mutableListOf<Map<String, Any>>()

            for (line in block.lines) {
                val elements = mutableListOf<String>()
                for (element in line.elements) {
                    elements.add(element.text)
                }

                lines.add(
                    mapOf(
                        "text" to line.text,
                        "confidence" to (line.confidence?.toDouble() ?: 0.0),
                        "elements" to elements
                    )
                )
            }

            blocks.add(
                mapOf(
                    "text" to block.text,
                    "confidence" to (block.confidence?.toDouble() ?: 0.0),
                    "lines" to lines
                )
            )
        }

        return mapOf(
            "rawText" to result.text,
            "blocks" to blocks,
            "blockCount" to result.textBlocks.size
        )
    }

    /**
     * Calculates average OCR confidence across all text blocks.
     *
     * @param result FirebaseVisionText from OCR
     * @return Average confidence score (0.0-1.0)
     */
    fun calculateAverageConfidence(result: FirebaseVisionText): Float {
        if (result.textBlocks.isEmpty()) return 0f

        val confidenceScores = result.textBlocks
            .mapNotNull { it.confidence?.toDouble() }

        return if (confidenceScores.isEmpty()) {
            0f
        } else {
            confidenceScores.average().toFloat()
        }
    }
}
