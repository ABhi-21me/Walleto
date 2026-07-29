package com.walleto.app.ui.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.local.entity.SavingsGoal
import com.walleto.app.data.local.entity.TransactionEntity
import com.walleto.app.data.repository.WalletoRepository
import com.walleto.app.domain.AiCategoryPredictor
import com.walleto.app.domain.OcrProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddTxState(
    val amount: String = "",
    val merchantName: String = "",
    val selectedCategory: String = "Food & Dining",
    val isProcessingOcr: Boolean = false,
    val isPredictingCategory: Boolean = false,
    val predictedCategory: String? = null,
    val isAutoPredicted: Boolean = false,
    val captureMethod: String = "MANUAL",
    val ocrConfidence: Float? = null
)

class AddTransactionViewModel(
    private val repository: WalletoRepository,
    private val ocrProcessor: OcrProcessor,
    private val aiPredictor: AiCategoryPredictor = AiCategoryPredictor()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTxState())
    val uiState: StateFlow<AddTxState> = _uiState.asStateFlow()

    fun updateAmount(amount: String) {
        _uiState.update { it.copy(amount = amount) }
    }

    fun updateMerchant(name: String) {
        _uiState.update { it.copy(merchantName = name) }
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category, predictedCategory = null, isAutoPredicted = false) }
    }

    fun processScreenshot(uri: Uri, apiKey: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingOcr = true, captureMethod = "SCREENSHOT_OCR") }
            val result = ocrProcessor.processImage(uri)

            if (result != null) {
                _uiState.update {
                    it.copy(
                        amount = result.amount?.toString() ?: it.amount,
                        merchantName = result.merchantName ?: it.merchantName,
                        isProcessingOcr = false,
                        ocrConfidence = if (result.amount != null && result.merchantName != null) 0.85f else 0.5f
                    )
                }
                predictCategory(apiKey)
            } else {
                _uiState.update { it.copy(isProcessingOcr = false) }
            }
        }
    }

    fun predictCategory(apiKey: String) {
        val currentAmount = _uiState.value.amount.toDoubleOrNull()
        val currentMerchant = _uiState.value.merchantName

        if (currentAmount != null && currentMerchant.isNotBlank()) {
            viewModelScope.launch {
                _uiState.update { it.copy(isPredictingCategory = true) }
                val prediction = aiPredictor.predictCategory(currentMerchant, currentAmount, apiKey)
                if (prediction != null && prediction.confidence >= 0.7f) {
                    _uiState.update {
                        it.copy(
                            isPredictingCategory = false,
                            predictedCategory = prediction.category,
                            isAutoPredicted = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isPredictingCategory = false,
                            predictedCategory = null,
                            isAutoPredicted = false
                        )
                    }
                }
            }
        }
    }

    fun saveTransaction(type: String, onComplete: () -> Unit) {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull() ?: return

        viewModelScope.launch {
            val tx = TransactionEntity(
                amount = amount,
                merchantName = state.merchantName,
                category = state.predictedCategory ?: state.selectedCategory,
                dateMillis = System.currentTimeMillis(),
                type = type,
                captureMethod = state.captureMethod,
                isAutoPredicted = state.isAutoPredicted,
                ocrConfidence = state.ocrConfidence
            )
            repository.insertTransaction(tx)
            onComplete()
        }
    }

    fun saveGoal(title: String, targetAmount: Double, emoji: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val goal = SavingsGoal(
                title = title,
                targetAmount = targetAmount,
                currentAmount = 0.0,
                emoji = emoji
            )
            repository.insertGoal(goal)
            onComplete()
        }
    }

    class Factory(
        private val repository: WalletoRepository,
        private val ocrProcessor: OcrProcessor
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddTransactionViewModel(repository, ocrProcessor) as T
        }
    }
}
