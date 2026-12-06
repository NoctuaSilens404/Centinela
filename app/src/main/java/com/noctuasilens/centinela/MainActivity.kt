package com.noctuasilens.centinela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.noctuasilens.centinela.ui.dashboard.DashboardViewModel
import com.noctuasilens.centinela.ui.navigation.CentinelaShell
import com.noctuasilens.centinela.ui.splash.SplashScreen
import com.noctuasilens.centinela.ui.theme.CentinelaTheme

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CentinelaTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 300),
                    label = "splashToMainCrossfade"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(onTimeout = { showSplash = false })
                    } else {
                        CentinelaShell(dashboardViewModel = dashboardViewModel)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-audita automáticamente al regresar de las pantallas de ajustes del SO
        dashboardViewModel.runAudit()
    }
}
