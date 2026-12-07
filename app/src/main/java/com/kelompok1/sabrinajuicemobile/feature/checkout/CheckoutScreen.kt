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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.DemoBanner
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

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

    val itemCount = products.sumOf { product -> quantities[product.id] ?: 0 }
    val totalRupiah = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }
    val nameIsInvalid = submitAttempted && customerName.isBlank()

    Scaffold(containerColor = SabrinaColors.Cream) { innerPadding ->
        if (products.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = SabrinaSpacing.X5),
                verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X4)
            ) {
                AppPageHeader(
                    title = "Checkout",
                    subtitle = "Ringkasan pesanan",
                    backDescription = "Kembali ke keranjang",
                    onBack = onBack
                )
                Text(
                    text = "Belum ada item untuk checkout.",
                    style = MaterialTheme.typography.titleMedium,
                    color = SabrinaColors.ForestGreen
                )
                PrimaryActionButton(
                    text = "Kembali ke keranjang",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SabrinaSpacing.X5)
                    .padding(bottom = SabrinaSpacing.X6)
            ) {
                AppPageHeader(
                    title = "Checkout",
                    subtitle = "Periksa pesanan dan isi data pelanggan.",
                    backDescription = "Kembali ke keranjang",
                    onBack = onBack
                )

                DemoBanner()
                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                CheckoutTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = "Nama pelanggan *",
                    isError = nameIsInvalid,
                    errorMessage = if (nameIsInvalid) "Nama wajib diisi." else null
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                CheckoutTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = "Nomor WhatsApp (opsional)",
                    placeholder = "Contoh: 081234567890",
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                CheckoutTextField(
                    value = orderNote,
                    onValueChange = { orderNote = it },
                    label = "Catatan (opsional)",
                    placeholder = "Contoh: gula sedikit",
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X5))

                OrderSummaryCard(
                    products = products,
                    quantities = quantities,
                    itemCount = itemCount,
                    totalRupiah = totalRupiah
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SabrinaRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
                ) {
                    Text(
                        text = "Mode demo lokal. Pesanan belum dikirim ke toko dan nomor antrean belum dibuat.",
                        modifier = Modifier.padding(SabrinaSpacing.X4),
                        style = MaterialTheme.typography.bodySmall,
                        color = SabrinaColors.ForestGreen
                    )
                }

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                PrimaryActionButton(
                    text = "Lihat konfirmasi lokal",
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
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CheckoutTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { if (placeholder != null) Text(placeholder) },
        singleLine = minLines == 1,
        minLines = minLines,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = {
            // Selalu sisakan satu baris bantuan agar layout tidak meloncat saat error muncul.
            Text(
                text = errorMessage ?: " ",
                fontSize = 13.sp,
                color = if (errorMessage != null) SabrinaColors.Error else Color.Transparent
            )
        },
        shape = RoundedCornerShape(SabrinaRadius.Control),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SabrinaColors.ForestGreen,
            unfocusedTextColor = SabrinaColors.ForestGreen,
            errorTextColor = SabrinaColors.ForestGreen,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = SabrinaColors.LeafGreen,
            unfocusedBorderColor = SabrinaColors.MutedText,
            errorBorderColor = SabrinaColors.Error,
            focusedLabelColor = SabrinaColors.LeafGreen,
            unfocusedLabelColor = SabrinaColors.MutedText,
            errorLabelColor = SabrinaColors.Error,
            focusedPlaceholderColor = SabrinaColors.MutedText,
            unfocusedPlaceholderColor = SabrinaColors.MutedText,
            errorSupportingTextColor = SabrinaColors.Error,
            cursorColor = SabrinaColors.LeafGreen,
            errorCursorColor = SabrinaColors.Error
        )
    )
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
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(SabrinaSpacing.X4),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            Text(
                text = "Ringkasan pesanan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.ForestGreen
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
                        color = SabrinaColors.ForestGreen
                    )
                    Text(
                        text = formatRupiah(product.priceRupiah * quantity),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.ForestGreen
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SabrinaSpacing.X1),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$itemCount item",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SabrinaColors.LeafGreen
                )
                Text(
                    text = "Total ${formatRupiah(totalRupiah)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.ForestGreen
                )
            }
        }
    }
}
