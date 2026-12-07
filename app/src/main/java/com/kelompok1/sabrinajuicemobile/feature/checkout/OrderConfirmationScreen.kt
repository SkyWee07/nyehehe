package com.kelompok1.sabrinajuicemobile.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrder
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.DemoBanner
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun OrderConfirmationScreen(
    order: LocalOrder,
    onViewStatus: () -> Unit,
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
                    text = "Lihat status lokal",
                    onClick = onViewStatus,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SabrinaSpacing.X5)
                .padding(bottom = SabrinaSpacing.X5),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X4)
        ) {
            AppPageHeader(
                title = "Konfirmasi",
                subtitle = "Pratinjau pesanan lokal",
                backDescription = "Kembali ke menu",
                onBack = onBackToMenu
            )
            DemoBanner()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SabrinaSpacing.X5),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
                ) {
                    Text(
                        text = "Referensi demo",
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                        color = SabrinaColors.LeafGreen
                    )
                    Text(
                        text = order.demoReference,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.ForestGreen
                    )
                    Text(
                        text = "Pelanggan: ${order.customerName}",
                        modifier = Modifier.padding(top = SabrinaSpacing.X2),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.ForestGreen
                    )
                    Text(
                        text = "${order.items.size} jenis produk · ${formatRupiah(order.totalRupiah)}",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.LeafGreen
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleCoral)
            ) {
                Text(
                    text = "Ini hanya tampilan lokal. Data belum dikirim ke Sabrina Juice; referensi ini bukan nomor pesanan atau nomor antrean.",
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = SabrinaColors.Error,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
