package com.walleto.app.domain

import com.walleto.app.BuildConfig
import com.walleto.app.data.local.WalletoConstants
import com.walleto.app.data.remote.GroqApiService
import com.walleto.app.data.remote.GroqMessage
import com.walleto.app.data.remote.GroqRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class CategoryPrediction(
    val category: String,
    val confidence: Float // simplified for MVP: Groq returns category, we assume high confidence if it matches exactly
)

class AiCategoryPredictor {
    private val apiService: GroqApiService

    init {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.groq.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            
        apiService = retrofit.create(GroqApiService::class.java)
    }

    suspend fun predictCategory(merchantName: String, amount: Double, apiKey: String): CategoryPrediction? {
        if (apiKey.isBlank()) return null

        val validCategories = WalletoConstants.CATEGORIES.joinToString(", ")
        val prompt = """
            You are a transaction categorizer for an Indian student budget app.
            Valid categories: $validCategories.
            Merchant: $merchantName
            Amount: $amount
            
            Return exactly ONE category from the valid list above that best matches. Do not return any other text, punctuation, or explanation.
        """.trimIndent()

        return try {
            val request = GroqRequest(
                messages = listOf(GroqMessage(role = "user", content = prompt))
            )
            val response = apiService.getCompletion(
                authHeader = "Bearer $apiKey",
                request = request
            )
            val predictedRaw = response.choices.firstOrNull()?.message?.content?.trim() ?: ""
            
            // Validate it's in the list
            val matchedCategory = WalletoConstants.CATEGORIES.find { it.equals(predictedRaw, ignoreCase = true) }
            
            if (matchedCategory != null) {
                CategoryPrediction(category = matchedCategory, confidence = 0.9f)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

