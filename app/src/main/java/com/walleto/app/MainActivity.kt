package com.walleto.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import com.walleto.app.data.local.PreferenceManager
import com.walleto.app.ui.navigation.AppNavigation
import com.walleto.app.ui.theme.WalletoTheme

class MainActivity : ComponentActivity() {

    private val isPendingCaptureState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            WalletoTheme {
                AppNavigation(
                    isPendingCapture = isPendingCaptureState.value,
                    onPendingCaptureHandled = {
                        PreferenceManager(this@MainActivity).clearPendingPaymentCapture()
                        isPendingCaptureState.value = false
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = PreferenceManager(this)
        if (prefs.isPendingPaymentCapture()) {
            isPendingCaptureState.value = true
        }
    }
}
