package com.upchiapas.kt_demohilt

import com.upchiapas.kt_demohilt.core.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kt_demohilt.core.navigation.AppNavHost
import com.upchiapas.kt_demohilt.core.settings.SettingsManager
import com.upchiapas.kt_demohilt.core.settings.ThemeMode
import com.upchiapas.kt_demohilt.core.settings.UserSettings
import com.upchiapas.kt_demohilt.ui.theme.Kt_demohiltTheme
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject

private val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settingsManager: SettingsManager

    /** Oferta a abrir cuando el usuario toca una notificación push. */
    private val pendingOfferId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readOfferFrom(intent)
        setContent {
            val settings by settingsManager.settings.collectAsStateWithLifecycle(initialValue = UserSettings())
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
                onDispose {}
            }

            Kt_demohiltTheme(darkTheme = darkTheme) {
                val offerId by pendingOfferId.collectAsStateWithLifecycle()
                AppNavHost(
                    pendingOfferId = offerId,
                    onOfferOpened = { pendingOfferId.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readOfferFrom(intent)
    }

    private fun readOfferFrom(intent: Intent?) {
        if (intent?.getStringExtra(NotificationHelper.EXTRA_TYPE) != "offer") return
        pendingOfferId.value = intent.getStringExtra(NotificationHelper.EXTRA_OFFER_ID)?.toLongOrNull()
    }
}
