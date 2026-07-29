package com.walleto.app.domain

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

data class OcrResult(
    val rawText: String,
    val amount: Double?,
    val merchantName: String?
)

class OcrProcessor(private val context: Context) {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun processImage(uri: Uri): OcrResult? {
        return try {
            val image = InputImage.fromFilePath(context, uri)
            val result = recognizer.process(image).await()
            val rawText = result.text

            // Basic regex parsing for Indian UPI receipts
            // Match Rs, INR, ₹ followed by amount
            val amountRegex = Regex("""(?:Rs\.?|INR|₹)\s*([\d,]+(?:\.\d{2})?)""", RegexOption.IGNORE_CASE)
            val amountMatch = amountRegex.find(rawText)
            
            val parsedAmount = amountMatch?.groupValues?.get(1)
                ?.replace(",", "")
                ?.toDoubleOrNull()

            // Simplistic heuristic for merchant name: looking for "Paid to" or similar
            val paidToRegex = Regex("""Paid to\s+([A-Za-z\s]+)""", RegexOption.IGNORE_CASE)
            val merchantMatch = paidToRegex.find(rawText)
            val merchantName = merchantMatch?.groupValues?.get(1)?.trim()

            OcrResult(
                rawText = rawText,
                amount = parsedAmount,
                merchantName = merchantName
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

