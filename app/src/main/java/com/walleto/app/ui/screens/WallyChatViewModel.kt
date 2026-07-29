package com.walleto.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.data.remote.GroqApiService
import com.walleto.app.data.remote.GroqMessage
import com.walleto.app.data.remote.GroqRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class WallyChatUiState(
    val userName: String = "",
    val monthlySpent: Double = 0.0,
    val monthlyBudget: Double = 0.0,
    val topCategory: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val apiKey: String = "",
    val isChatStarted: Boolean = false
)

class WallyChatViewModel(
    private val repository: WalletoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WallyChatUiState())
    val uiState: StateFlow<WallyChatUiState> = _uiState.asStateFlow()

    private val groqService: GroqApiService by lazy {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        Retrofit.Builder()
            .baseUrl("https://api.groq.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqApiService::class.java)
    }

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                repository.getUserProfile(),
                repository.getAllTransactions()
            ) { profile, txs ->
                val name = profile?.name.orEmpty().ifBlank { "Friend" }
                val budget = profile?.monthlyBudget ?: 0.0
                val spent = txs.filter { it.type == "SPENT" }.sumOf { it.amount }
                val topCat = txs.filter { it.type == "SPENT" }
                    .groupBy { it.category }
                    .maxByOrNull { entry -> entry.value.sumOf { it.amount } }?.key ?: "Expenses"

                _uiState.value.copy(
                    userName = name,
                    monthlySpent = spent,
                    monthlyBudget = budget,
                    topCategory = topCat
                )
            }.collect { updatedState ->
                _uiState.update { it.copy(
                    userName = updatedState.userName,
                    monthlySpent = updatedState.monthlySpent,
                    monthlyBudget = updatedState.monthlyBudget,
                    topCategory = updatedState.topCategory
                ) }
            }
        }
    }

    fun setApiKey(key: String) {
        _uiState.update { it.copy(apiKey = key) }
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank() || _uiState.value.isLoading) return

        val state = _uiState.value
        val userMsg = ChatMessage(content = userText.trim(), isUser = true)
        val updatedMessages = state.messages + userMsg

        _uiState.update {
            it.copy(
                messages = updatedMessages,
                isLoading = true,
                isChatStarted = true
            )
        }

        viewModelScope.launch {
            try {
                val apiKey = state.apiKey
                if (apiKey.isBlank()) {
                    val noKeyReply = ChatMessage(
                        content = "Bhai pehle Settings mein jaake Groq API key daal! Key ke bina main advice nahi de sakta 🔑",
                        isUser = false
                    )
                    _uiState.update { it.copy(messages = it.messages + noKeyReply, isLoading = false) }
                    return@launch
                }

                // System prompt using REAL data for live sarcastic/roast generation
                val systemPrompt = """
                    You are Wally, a sarcastic but caring personal finance companion for Indian college students.
                    User info: Name = ${state.userName}, Spent this month = ₹${state.monthlySpent.toInt()}, Monthly Budget = ₹${state.monthlyBudget.toInt()}, Top Category = ${state.topCategory}.
                    Instructions:
                    1. Speak in witty Hinglish (mix of Hindi and English).
                    2. Use the user's real spending data above to give live, funny, sarcastic roasts about their expenses if they overspend, but offer real tips.
                    3. Keep answers concise (2-3 sentences).
                    4. CRITICAL: NEVER output raw markdown formatting (no backticks, no **, no #, no bullet stars). Plain text with emojis only.
                """.trimIndent()

                val apiMessages = mutableListOf(GroqMessage(role = "system", content = systemPrompt))
                updatedMessages.forEach { msg ->
                    apiMessages.add(GroqMessage(role = if (msg.isUser) "user" else "assistant", content = msg.content))
                }

                val response = groqService.getCompletion(
                    authHeader = "Bearer $apiKey",
                    request = GroqRequest(messages = apiMessages)
                )

                val rawReply = response.choices.firstOrNull()?.message?.content ?: "Wally network break par hai, thodi der baad try kar 😴"

                // Carried-forward critical fix: Strip raw markdown from response
                val cleanReply = stripMarkdown(rawReply)

                val aiMsg = ChatMessage(content = cleanReply, isUser = false)
                _uiState.update { it.copy(messages = it.messages + aiMsg, isLoading = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                val errorMsg = ChatMessage(
                    content = "Kuch network issue ho gaya lagta hai! Retrying again later 🤕",
                    isUser = false
                )
                _uiState.update { it.copy(messages = it.messages + errorMsg, isLoading = false) }
            }
        }
    }

    private fun stripMarkdown(input: String): String {
        return input
            .replace(Regex("```[\\s\\S]*?```"), "")
            .replace(Regex("`([^`]*)`"), "$1")
            .replace(Regex("\\*\\*([^*]*)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]*)\\*"), "$1")
            .replace(Regex("^#+\\s", RegexOption.MULTILINE), "")
            .trim()
    }

    class Factory(private val repository: WalletoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WallyChatViewModel(repository) as T
        }
    }
}
