package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.ads.UnityAdsManager
import com.example.ui.AppViewModel
import com.example.ui.navigation.SslcAppShell
import com.example.ui.theme.SslcMasterTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        val app = application as SslcMasterApplication
        AppViewModel.factory(
            curriculum = app.curriculumRepository,
            studyRepository = app.studyRepository,
            networkMonitor = app.networkMonitor
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
            SslcMasterTheme(themePreference = uiState.settings.themePreference) {
                SslcAppShell(viewModel = appViewModel)
            }
        }

        // Defer Unity Ads SDK initialization until after the Activity window and first Compose frame settle,
        // and strictly invoke it on the Android Main Thread so internal Chromium WebView initialization
        // never collides with cold-start UI bootstrapping.
        lifecycleScope.launch {
            val app = application as SslcMasterApplication
            val consentGranted = withContext(Dispatchers.IO) {
                app.preferencesRepository.settingsFlow.first().privacyConsentGranted
            }
            delay(500L)
            if (!isFinishing && !isDestroyed) {
                UnityAdsManager.initialize(
                    context = applicationContext,
                    privacyConsentGranted = consentGranted
                )
            }
        }
    }
}
