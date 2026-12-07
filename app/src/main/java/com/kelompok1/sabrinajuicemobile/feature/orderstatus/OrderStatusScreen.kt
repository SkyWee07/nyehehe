package com.kelompok1.sabrinajuicemobile.feature.orderstatus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.DemoBanner
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun OrderStatusScreen(
    order: LocalOrder,
    onBackToConfirmation: () -> Unit,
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
                    text = "Lihat konfirmasi lokal",
                    onClick = onBackToConfirmation,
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
                title = "Status pesanan",
                subtitle = "Informasi lokal untuk prototipe",
                backDescription = "Kembali ke konfirmasi",
                onBack = onBackToConfirmation
            )
            DemoBanner()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleCoral)
            ) {
                Column(
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
                ) {
                    Text(
                        text = "Belum dikirim ke toko",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.Error
                    )
                    Text(
                        text = "Backend belum terhubung. Jadi belum ada pesanan yang diterima atau diproses.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.ForestGreen
                    )
                    Text(
                        text = "Nomor antrean: belum tersedia",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SabrinaColors.ForestGreen
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
                ) {
                    Text(
                        text = "Ringkasan lokal",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.ForestGreen
                    )
                    StatusDetailRow("Referensi demo", order.demoReference)
                    StatusDetailRow("Nama pelanggan", order.customerName)
                    StatusDetailRow("Jumlah jenis produk", order.items.size.toString())
                    StatusDetailRow("Total contoh", formatRupiah(order.totalRupiah))
                    if (order.note.isNotBlank()) {
                        StatusDetailRow("Catatan", order.note)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
            ) {
                Column(
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
                ) {
                    Text(
                        text = "Yang terjadi di prototipe",
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.ForestGreen
                    )
                    StatusStep(
                        title = "Form checkout diisi",
                        description = "Data hanya digunakan di sesi aplikasi ini."
                    )
                    StatusStep(
                        title = "Belum ada komunikasi dengan server",
                        description = "Status pesanan nyata akan ditambahkan setelah integrasi backend."
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = SabrinaColors.LeafGreen
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = SabrinaColors.ForestGreen
        )
    }
}

@Composable
private fun StatusStep(title: String, description: String) {
    Column {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = SabrinaColors.ForestGreen
        )
        Text(
            text = description,
            modifier = Modifier.padding(top = SabrinaSpacing.X1),
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = SabrinaColors.LeafGreen
        )
    }
}
