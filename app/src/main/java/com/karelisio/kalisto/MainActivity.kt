package com.karelisio.kalisto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.karelisio.kalisto.ui.KalistoRoot
import com.karelisio.kalisto.ui.theme.KalistoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as KalistoApp).container
        setContent {
            KalistoTheme {
                KalistoRoot(appVersion = container.appVersion, viewModelFactory = container.viewModelFactory)
            }
        }
    }
}
