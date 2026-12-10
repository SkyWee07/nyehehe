package com.kelompok1.sabrinajuicemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaJuiceMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Konten aplikasi menggunakan latar krem/terang, sehingga ikon sistem dibuat gelap.
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = true

        setContent {
            SabrinaJuiceMobileTheme {
                ConnectedCustomerApp()
            }
        }
    }
}
