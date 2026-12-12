package com.momentbox.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentbox.app.domain.model.AppSettings
import com.momentbox.app.ui.navigation.MomentBoxNavHost
import com.momentbox.app.ui.theme.MomentBoxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val locator = (application as MomentBoxApp).locator

        setContent {
            val settings by locator.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())

            MomentBoxTheme(themeMode = settings.themeMode) {
                MomentBoxNavHost(locator = locator)
            }
        }
    }
}
