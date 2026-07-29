package com.walleto.app.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class PreferenceManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "walleto_app_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    fun getLoggedInUserId(): Int? {
        val id = prefs.getInt(KEY_LOGGED_IN_USER_ID, -1)
        return if (id != -1) id else null
    }

    fun setLoggedInUserId(id: Int?) {
        if (id != null) {
            prefs.edit().putInt(KEY_LOGGED_IN_USER_ID, id).apply()
        } else {
            prefs.edit().remove(KEY_LOGGED_IN_USER_ID).apply()
        }
    }

    fun isPendingPaymentCapture(): Boolean {
        return prefs.getBoolean(KEY_PENDING_PAYMENT_CAPTURE, false)
    }

    fun setPendingPaymentCapture(pending: Boolean) {
        prefs.edit().putBoolean(KEY_PENDING_PAYMENT_CAPTURE, pending).apply()
    }

    fun clearPendingPaymentCapture() {
        prefs.edit()
            .putBoolean(KEY_PENDING_PAYMENT_CAPTURE, false)
            .apply()
    }

    companion object {
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_LOGGED_IN_USER_ID = "logged_in_user_id"
        private const val KEY_PENDING_PAYMENT_CAPTURE = "pending_payment_capture"
    }
}
