package com.kelompok1.sabrinajuicemobile.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah

private val CheckoutForestGreen = Color(0xFF1B4332)
private val CheckoutLeafGreen = Color(0xFF2D6A4F)
private val CheckoutCream = Color(0xFFFFFAF5)
private val CheckoutPaleMint = Color(0xFFE8F5EE)

@Composable
fun CheckoutScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    onBack: () -> Unit,
    onSubmit: (
        customerName: String,
        whatsappNumber: String,
        note: String
    ) -> Unit
) {
    var customerName by rememberSaveable { mutableStateOf("") }
    var whatsappNumber by rememberSaveable { mutableStateOf("") }
    var orderNote by rememberSaveable { mutableStateOf("") }
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    val itemCount = products.sumOf { product ->
        quantities[product.id] ?: 0
    }

    val totalRupiah = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

    val nameIsInvalid = submitAttempted && customerName.isBlank()

    Scaffold(containerColor = CheckoutCream) { innerPadding ->
        if (products.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum ada item untuk checkout.",
                    style = MaterialTheme.typography.titleMedium,
                    color = CheckoutForestGreen
                )

                Button(
                    onClick = onBack,
                    modifier = Modifier.padding(top = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CheckoutForestGreen
                    )
                ) {
                    Text("Kembali ke keranjang")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(
                        horizontal = 0.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = "← Kembali ke keranjang",
                        color = CheckoutForestGreen
                    )
                }

                Text(
                    text = "Checkout",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = CheckoutForestGreen
                )

                Text(
                    text = "Periksa pesanan dan isi data pelanggan.",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CheckoutLeafGreen
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama pelanggan *") },
                    singleLine = true,
                    isError = nameIsInvalid,
                    supportingText = {
                        if (nameIsInvalid) {
                            Text("Nama wajib diisi.")
                        }
                    },
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor WhatsApp (opsional)") },
                    placeholder = { Text("Contoh: 081234567890") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = orderNote,
                    onValueChange = { orderNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan (opsional)") },
                    placeholder = { Text("Contoh: gula sedikit") },
                    minLines = 3,
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                OrderSummaryCard(
                    products = products,
                    quantities = quantities,
                    itemCount = itemCount,
                    totalRupiah = totalRupiah
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CheckoutPaleMint
                    )
                ) {
                    Text(
                        text = "Mode lokal: data ini hanya dipakai untuk melihat alur aplikasi. Pesanan belum dikirim ke toko dan nomor antrean belum dibuat.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = CheckoutForestGreen
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        submitAttempted = true

                        if (customerName.isNotBlank()) {
                            onSubmit(
                                customerName.trim(),
                                whatsappNumber.trim(),
                                orderNote.trim()
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CheckoutForestGreen
                    )
                ) {
                    Text("Lihat konfirmasi lokal")
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    itemCount: Int,
    totalRupiah: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Ringkasan pesanan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CheckoutForestGreen
            )

            products.forEach { product ->
                val quantity = quantities[product.id] ?: 0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${product.name} × $quantity",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CheckoutForestGreen
                    )

                    Text(
                        text = formatRupiah(product.priceRupiah * quantity),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CheckoutForestGreen
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$itemCount item",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CheckoutLeafGreen
                )

                Text(
                    text = "Total ${formatRupiah(totalRupiah)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CheckoutForestGreen
                )
            }
        }
    }
}