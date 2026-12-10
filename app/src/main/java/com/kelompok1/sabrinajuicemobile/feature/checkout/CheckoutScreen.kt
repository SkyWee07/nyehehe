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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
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
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun ConnectedCheckoutScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    customerName: String,
    whatsappNumber: String,
    paymentMethod: String,
    onPaymentMethodChange: (String) -> Unit,
    isSubmitting: Boolean,
    submitError: String?,
    onBack: () -> Unit,
    onSubmit: (note: String, paymentMethod: String) -> Unit
) {
    var orderNote by rememberSaveable { mutableStateOf("") }

    val itemCount = products.sumOf { product -> quantities[product.id] ?: 0 }
    val totalRupiah = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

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

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SabrinaRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
                ) {
                    Column(modifier = Modifier.padding(SabrinaSpacing.X4)) {
                        Text("Pesanan atas nama", color = SabrinaColors.LeafGreen, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = customerName.ifBlank { "Akun pelanggan" },
                            color = SabrinaColors.ForestGreen,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (whatsappNumber.isNotBlank() && whatsappNumber != "-") {
                            Text(whatsappNumber, color = SabrinaColors.MutedText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                CheckoutTextField(
                    value = orderNote,
                    onValueChange = { orderNote = it },
                    label = "Catatan (opsional)",
                    placeholder = "Contoh: gula sedikit",
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X5))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SabrinaRadius.Card),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(SabrinaSpacing.X4),
                        verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
                    ) {
                        Text(
                            text = "Metode pembayaran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SabrinaColors.ForestGreen
                        )
                        PaymentChoiceRow("Tunai saat ambil", paymentMethod == "cash") {
                            onPaymentMethodChange("cash")
                        }
                        PaymentChoiceRow("QRIS", paymentMethod == "qris") {
                            onPaymentMethodChange("qris")
                        }
                        if (paymentMethod == "qris") {
                            Text(
                                text = "QRIS berlaku 5 menit. Tunjukkan bukti pembayaran ke kasir untuk verifikasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SabrinaColors.LeafGreen
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SabrinaSpacing.X5))

                OrderSummaryCard(
                    products = products,
                    quantities = quantities,
                    itemCount = itemCount,
                    totalRupiah = totalRupiah
                )

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                if (!submitError.isNullOrBlank()) {
                    Text(submitError, style = MaterialTheme.typography.bodyMedium, color = SabrinaColors.Error)
                }

                Spacer(modifier = Modifier.height(SabrinaSpacing.X4))

                PrimaryActionButton(
                    text = if (isSubmitting) "Mengirim pesanan…" else "Kirim pesanan",
                    onClick = { onSubmit(orderNote.trim(), paymentMethod) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting
                )
            }
        }
    }
}

/** Compatibility wrapper used by the old local-demo route while MainActivity migrates. */
@Composable
fun CheckoutScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    onBack: () -> Unit,
    onSubmit: (customerName: String, whatsappNumber: String, note: String) -> Unit
) {
    ConnectedCheckoutScreen(
        products = products,
        quantities = quantities,
        customerName = "",
        whatsappNumber = "",
        paymentMethod = "cash",
        onPaymentMethodChange = {},
        isSubmitting = false,
        submitError = null,
        onBack = onBack,
        onSubmit = { note, _ -> onSubmit("", "", note) }
    )
}

@Composable
private fun PaymentChoiceRow(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = title, color = SabrinaColors.ForestGreen)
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
