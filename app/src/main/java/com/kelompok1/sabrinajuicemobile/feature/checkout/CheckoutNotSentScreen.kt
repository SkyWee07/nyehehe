package com.kelompok1.sabrinajuicemobile.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun CheckoutNotSentScreen(
    onBackToCart: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Scaffold(
        containerColor = SabrinaColors.Cream,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = SabrinaSpacing.X5)
                    .padding(bottom = SabrinaSpacing.X4),
                verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
            ) {
                PrimaryActionButton(
                    text = "Kembali ke keranjang",
                    onClick = onBackToCart,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SabrinaRadius.Control)
                ) {
                    Text("Kembali ke menu", color = SabrinaColors.ForestGreen)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = SabrinaSpacing.X5, vertical = SabrinaSpacing.X3),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X4)
        ) {
            AppPageHeader(
                title = "Checkout",
                subtitle = "Status pengiriman data",
                backDescription = "Kembali ke keranjang",
                onBack = onBackToCart
            )
            Text(
                text = "Data checkout sudah diperiksa",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.ForestGreen
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleCoral)
            ) {
                Column(
                    modifier = Modifier.padding(SabrinaSpacing.X5),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
                ) {
                    Text(
                        text = "Pesanan belum dikirim",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.Error
                    )
                    Text(
                        text = "Backend belum terhubung. Belum ada pesanan atau nomor antrean yang dibuat.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.ForestGreen
                    )
                }
            }
            Text(
                text = "Setelah API tersedia, checkout akan mengirim pesanan dan menampilkan hasil dari server.",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.MutedText,
                textAlign = TextAlign.Start
            )
        }
    }
}
