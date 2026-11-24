package com.kelompok1.sabrinajuicemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaJuiceMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SabrinaJuiceMobileTheme {
                CustomerApp()
            }
        }
    }
}