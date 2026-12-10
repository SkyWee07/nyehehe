package com.kelompok1.sabrinajuicemobile.feature.checkout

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrder
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.toPaymentLabel
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.toPaymentStatusLabel
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.toStatusLabel
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun ConnectedOrderStatusScreen(
    order: LocalOrder,
    isRefreshing: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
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
                verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
            ) {
                PrimaryActionButton("Muat ulang status", onRefresh, Modifier.fillMaxWidth(), enabled = !isRefreshing)
                OutlinedButton(onClick = onBackToConfirmation, modifier = Modifier.fillMaxWidth()) {
                    Text("Kembali ke konfirmasi", color = SabrinaColors.ForestGreen)
                }
                OutlinedButton(onClick = onBackToMenu, modifier = Modifier.fillMaxWidth()) {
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
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            AppPageHeader(
                title = "Status pesanan",
                subtitle = "Data diperbarui dari server",
                backDescription = "Kembali ke konfirmasi",
                onBack = onBackToConfirmation
            )
            if (isRefreshing) CircularProgressIndicator(color = SabrinaColors.LeafGreen)
            if (!errorMessage.isNullOrBlank()) Text(errorMessage, color = SabrinaColors.Error)

            StatusCard("Pesanan #${order.orderId ?: "–"}", "Antrean ${order.queueNumber ?: "–"}") {
                StatusDetail("Status pesanan", order.status.toStatusLabel())
                StatusDetail("Metode bayar", order.paymentMethod.toPaymentLabel())
                StatusDetail("Status pembayaran", order.paymentStatus.toPaymentStatusLabel())
                StatusDetail("Total", formatRupiah(order.totalRupiah))
                if (order.paymentDeadline != null && order.paymentStatus == "unpaid") {
                    StatusDetail("Batas pembayaran", order.paymentDeadline)
                }
            }

            StatusCard("Rincian item", "${order.items.size} jenis produk") {
                order.items.forEach { item ->
                    StatusDetail(
                        "${item.productName} × ${item.quantity}",
                        formatRupiah(item.unitPriceRupiah * item.quantity)
                    )
                }
                if (order.note.isNotBlank()) StatusDetail("Catatan", order.note)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
            ) {
                Text(
                    text = "Status pesanan berubah setelah diproses toko. Untuk QRIS, pembayaran diverifikasi kasir secara manual.",
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    color = SabrinaColors.ForestGreen
                )
            }
        }
    }
}

@Composable
private fun StatusCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(
            modifier = Modifier.padding(SabrinaSpacing.X4),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
        ) {
            Text(title, color = SabrinaColors.ForestGreen, fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Text(subtitle, color = SabrinaColors.LeafGreen, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            content()
        }
    }
}

@Composable
private fun StatusDetail(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, modifier = Modifier.weight(1f), color = SabrinaColors.MutedText, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
        Text(value, modifier = Modifier.weight(1f), color = SabrinaColors.ForestGreen, fontWeight = FontWeight.SemiBold, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
    }
}
