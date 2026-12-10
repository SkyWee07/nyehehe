package com.kelompok1.sabrinajuicemobile.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kelompok1.sabrinajuicemobile.data.remote.PaymentInfoDto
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
fun ConnectedOrderConfirmationScreen(
    order: LocalOrder,
    paymentInfo: PaymentInfoDto?,
    paymentLoading: Boolean,
    paymentError: String?,
    onViewStatus: () -> Unit,
    onBackToMenu: () -> Unit,
    onViewHistory: () -> Unit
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
                PrimaryActionButton("Lihat status pesanan", onViewStatus, Modifier.fillMaxWidth())
                OutlinedButton(onClick = onViewHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("Riwayat pesanan", color = SabrinaColors.ForestGreen)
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
                title = "Pesanan diterima",
                subtitle = "Konfirmasi dari server Sabrina Juice",
                backDescription = "Kembali ke menu",
                onBack = onBackToMenu
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
            ) {
                Column(modifier = Modifier.padding(SabrinaSpacing.X4), verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)) {
                    Text("Nomor pesanan", color = SabrinaColors.LeafGreen)
                    Text("#${order.orderId ?: "–"}", color = SabrinaColors.ForestGreen, fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
                    Text("Nomor antrean: ${order.queueNumber ?: "–"}", color = SabrinaColors.ForestGreen)
                    Text("Status: ${order.status.toStatusLabel()}", color = SabrinaColors.ForestGreen)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
            ) {
                Column(modifier = Modifier.padding(SabrinaSpacing.X4), verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)) {
                    Text("Ringkasan", color = SabrinaColors.ForestGreen, fontWeight = FontWeight.Bold)
                    order.items.forEach { item ->
                        Text("${item.productName} × ${item.quantity} · ${formatRupiah(item.unitPriceRupiah * item.quantity)}", color = SabrinaColors.ForestGreen)
                    }
                    Text("Total ${formatRupiah(order.totalRupiah)}", color = SabrinaColors.ForestGreen, fontWeight = FontWeight.Bold)
                    if (order.note.isNotBlank()) Text("Catatan: ${order.note}", color = SabrinaColors.MutedText)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
            ) {
                Column(modifier = Modifier.padding(SabrinaSpacing.X4), verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)) {
                    Text("Pembayaran ${order.paymentMethod.toPaymentLabel()}", color = SabrinaColors.ForestGreen, fontWeight = FontWeight.Bold)
                    Text("Status: ${order.paymentStatus.toPaymentStatusLabel()}", color = SabrinaColors.ForestGreen)
                    if (paymentInfo?.petunjuk != null) Text(paymentInfo.petunjuk, color = SabrinaColors.ForestGreen)
                    else if (order.paymentMethod == "cash") Text("Bayar tunai ke kasir saat mengambil pesanan.", color = SabrinaColors.ForestGreen)
                    if (order.paymentMethod == "qris") {
                        if (paymentLoading) {
                            CircularProgressIndicator(color = SabrinaColors.LeafGreen)
                        } else if (paymentError != null) {
                            Text(paymentError, color = SabrinaColors.Error)
                        } else {
                            paymentInfo?.qrisImageUrl?.let { imageUrl ->
                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = "Kode pembayaran QRIS",
                                    modifier = Modifier.fillMaxWidth().height(240.dp)
                                )
                            }
                        }
                        paymentInfo?.paymentDeadline?.let { Text("Batas pembayaran: $it", color = SabrinaColors.ForestGreen) }
                    }
                }
            }
        }
    }
}
