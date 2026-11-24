package com.kelompok1.sabrinajuicemobile.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.feature.orderstatus.LocalOrder

private val ConfirmationForestGreen = Color(0xFF1B4332)
private val ConfirmationLeafGreen = Color(0xFF2D6A4F)
private val ConfirmationCream = Color(0xFFFFFAF5)
private val ConfirmationPaleMint = Color(0xFFE8F5EE)

@Composable
fun OrderConfirmationScreen(
    order: LocalOrder,
    onViewStatus: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Scaffold(containerColor = ConfirmationCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Pratinjau konfirmasi",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ConfirmationForestGreen,
                textAlign = TextAlign.Center
            )

            Text(
                text = "KONFIRMASI LOKAL · DEMO",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ConfirmationLeafGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Referensi demo",
                        style = MaterialTheme.typography.labelLarge,
                        color = ConfirmationLeafGreen
                    )

                    Text(
                        text = order.demoReference,
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ConfirmationForestGreen
                    )

                    Text(
                        text = "Pelanggan: ${order.customerName}",
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ConfirmationForestGreen
                    )

                    Text(
                        text = "${order.items.size} jenis produk · ${formatRupiah(order.totalRupiah)}",
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ConfirmationLeafGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ConfirmationPaleMint
                )
            ) {
                Text(
                    text = "Ini hanya tampilan lokal. Data belum dikirim ke Sabrina Juice; referensi ini bukan nomor pesanan atau nomor antrean.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = ConfirmationForestGreen,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onViewStatus,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ConfirmationForestGreen
                )
            ) {
                Text("Lihat status lokal")
            }

            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Kembali ke menu",
                    color = ConfirmationForestGreen
                )
            }
        }
    }
}