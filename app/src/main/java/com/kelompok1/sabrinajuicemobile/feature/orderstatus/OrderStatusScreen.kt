package com.kelompok1.sabrinajuicemobile.feature.orderstatus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah

private val StatusForestGreen = Color(0xFF1B4332)
private val StatusLeafGreen = Color(0xFF2D6A4F)
private val StatusCream = Color(0xFFFFFAF5)
private val StatusPaleMint = Color(0xFFE8F5EE)
private val StatusPaleCoral = Color(0xFFFFE9E2)

@Composable
fun OrderStatusScreen(
    order: LocalOrder,
    onBackToConfirmation: () -> Unit,
    onBackToMenu: () -> Unit
) {
    Scaffold(containerColor = StatusCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            TextButton(
                onClick = onBackToConfirmation,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "← Kembali ke konfirmasi",
                    color = StatusForestGreen
                )
            }

            Text(
                text = "Status pesanan",
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = StatusForestGreen
            )

            Text(
                text = "MODE LOKAL · DEMO",
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = StatusLeafGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = StatusPaleCoral
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Belum dikirim ke toko",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = StatusForestGreen
                    )

                    Text(
                        text = "Backend belum terhubung. Jadi belum ada pesanan yang diterima atau diproses.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusForestGreen
                    )

                    Text(
                        text = "Nomor antrean: belum tersedia",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusForestGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ringkasan lokal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusForestGreen
                    )

                    StatusDetailRow(
                        label = "Referensi demo",
                        value = order.demoReference
                    )

                    StatusDetailRow(
                        label = "Nama pelanggan",
                        value = order.customerName
                    )

                    StatusDetailRow(
                        label = "Jumlah jenis produk",
                        value = order.items.size.toString()
                    )

                    StatusDetailRow(
                        label = "Total contoh",
                        value = formatRupiah(order.totalRupiah)
                    )

                    if (order.note.isNotBlank()) {
                        StatusDetailRow(
                            label = "Catatan",
                            value = order.note
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = StatusPaleMint
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Yang terjadi di prototipe",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusForestGreen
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

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBackToMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusForestGreen
                )
            ) {
                Text("Kembali ke menu")
            }

            OutlinedButton(
                onClick = onBackToConfirmation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Lihat konfirmasi lokal",
                    color = StatusForestGreen
                )
            }
        }
    }
}

@Composable
private fun StatusDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = StatusLeafGreen
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = StatusForestGreen
        )
    }
}

@Composable
private fun StatusStep(
    title: String,
    description: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = StatusForestGreen
        )

        Text(
            text = description,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodySmall,
            color = StatusLeafGreen
        )
    }
}