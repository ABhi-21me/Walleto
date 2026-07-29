package com.walleto.app.ui.screens.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.walleto.app.data.local.dao.UserDao
import com.walleto.app.data.local.entity.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingState(
    val name: String = "",
    val monthlyBudget: String = "0"
)

class OnboardingViewModel(
    application: Application,
    private val userDao: UserDao
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(OnboardingState())
    val uiState: StateFlow<OnboardingState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateBudget(budget: String) {
        _uiState.update { it.copy(monthlyBudget = budget) }
    }

    fun saveUserProfile(onComplete: () -> Unit) {
        val state = _uiState.value
        val budgetDouble = state.monthlyBudget.toDoubleOrNull() ?: 0.0

        val userProfile = UserProfile(
            id = 1,
            name = state.name.trim(),
            email = "",
            monthlyBudget = budgetDouble,
            occupation = "Student",
            WalletoScore = 0
        )

        viewModelScope.launch {
            userDao.insertOrUpdateProfile(userProfile)
            val prefs = com.walleto.app.data.local.PreferenceManager(getApplication())
            prefs.setOnboardingCompleted(true)
            prefs.setLoggedInUserId(userProfile.id)
            onComplete()
        }
    }

    class Factory(
        private val application: Application,
        private val userDao: UserDao
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(application, userDao) as T
        }
    }
}
