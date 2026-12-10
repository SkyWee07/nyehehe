package com.kelompok1.sabrinajuicemobile.feature.orderstatus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.data.remote.CustomerProfileDto
import com.kelompok1.sabrinajuicemobile.data.remote.OrderDto
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun OrderHistoryScreen(
    profile: CustomerProfileDto?,
    orders: List<OrderDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSelectOrder: (Int) -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean
) {
    Scaffold(containerColor = SabrinaColors.Cream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = SabrinaSpacing.X5),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            AppPageHeader(
                title = "Akun & pesanan",
                subtitle = profile?.nama?.takeIf { it.isNotBlank() } ?: profile?.username,
                backDescription = "Kembali ke menu",
                onBack = onBack
            )

            if (!profile?.whatsappNumber.isNullOrBlank() && profile?.whatsappNumber != "-") {
                Text(
                    text = "WhatsApp: ${profile?.whatsappNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SabrinaColors.MutedText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
            ) {
                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading
                ) { Text("Muat ulang") }
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.weight(1f),
                    enabled = !isLoggingOut
                ) { Text(if (isLoggingOut) "Keluar…" else "Keluar") }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SabrinaColors.Error
                )
            }

            when {
                isLoading && orders.isEmpty() -> {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) { CircularProgressIndicator(color = SabrinaColors.LeafGreen) }
                }
                orders.isEmpty() -> {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Belum ada pesanan", color = SabrinaColors.ForestGreen)
                        PrimaryActionButton(
                            text = "Lihat menu",
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth().padding(top = SabrinaSpacing.X3)
                        )
                    }
                }
                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = SabrinaSpacing.X5),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
                ) {
                    items(items = orders, key = { it.orderId ?: it.createdAt.orEmpty() }) { order ->
                        OrderHistoryCard(order = order) {
                            order.orderId?.let(onSelectOrder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(order: OrderDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(
            modifier = Modifier.padding(SabrinaSpacing.X4),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pesanan #${order.orderId ?: "–"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.ForestGreen
                )
                Text(
                    text = order.status.toStatusLabel(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SabrinaColors.LeafGreen
                )
            }
            Text(
                text = "Antrean ${order.queueNumber ?: "–"} · ${order.paymentMethod.toPaymentLabel()}",
                style = MaterialTheme.typography.bodySmall,
                color = SabrinaColors.MutedText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pembayaran: ${order.paymentStatus.toPaymentStatusLabel()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SabrinaColors.MutedText
                )
                Text(
                    text = formatRupiah(order.totalPrice ?: 0),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.ForestGreen
                )
            }
        }
    }
}

internal fun String?.toStatusLabel(): String = when (this?.lowercase()) {
    "received", "pending", "diterima" -> "Diterima"
    "processing", "diproses", "proses" -> "Diproses"
    "ready_for_pickup", "siap", "siap_diambil" -> "Siap diambil"
    "completed", "selesai" -> "Selesai"
    "cancelled", "batal", "dibatalkan" -> "Dibatalkan"
    else -> this?.replaceFirstChar { it.titlecase() } ?: "Belum diketahui"
}

internal fun String?.toPaymentLabel(): String = when (this?.lowercase()) {
    "qris" -> "QRIS"
    "cash" -> "Tunai"
    else -> this ?: "–"
}

internal fun String?.toPaymentStatusLabel(): String = when (this?.lowercase()) {
    "paid" -> "Lunas"
    "unpaid" -> "Menunggu pembayaran"
    "expired" -> "Kedaluwarsa"
    else -> this ?: "–"
}
