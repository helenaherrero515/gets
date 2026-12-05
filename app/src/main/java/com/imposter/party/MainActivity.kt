package com.imposter.party

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.data.settings.AppSettings
import com.imposter.party.navigation.ImposterNavHost
import com.imposter.party.ui.intro.IntroAnimation
import com.imposter.party.ui.theme.ImposterTheme
import com.imposter.party.ui.theme.LocalEntranceGate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared-device secrecy: block screenshots, screen recording and the recents thumbnail.
        if (!BuildConfig.ALLOW_SCREENSHOTS) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        // Light app: dark system-bar icons on a transparent bar.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        val settingsFlow = (application as ImposterApp).container.settingsRepository.settings
        setContent {
            val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
            // Opening animation once per launch (kept across rotation); skipped with Reduce motion.
            var showIntro by rememberSaveable { mutableStateOf(true) }
            // Entrance animations wait for the intro to start lifting away (see LocalEntranceGate).
            val entrances = remember { mutableStateOf(!showIntro) }
            LaunchedEffect(showIntro, settings.reducedMotion) {
                if (!showIntro || settings.reducedMotion) entrances.value = true
            }
            ImposterTheme(reducedMotion = settings.reducedMotion) {
                CompositionLocalProvider(LocalEntranceGate provides entrances) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        ImposterNavHost(settings)
                        if (showIntro && !settings.reducedMotion) {
                            IntroAnimation(onLeaving = { entrances.value = true }, onFinished = { showIntro = false })
                        }
                    }
                }
            }
        }
    }
}
