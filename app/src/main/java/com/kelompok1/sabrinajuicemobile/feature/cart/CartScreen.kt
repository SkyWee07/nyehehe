package com.kelompok1.sabrinajuicemobile.feature.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.QuantityStepper
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun CartScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    onBack: () -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onCheckout: () -> Unit
) {
    val itemCount = products.sumOf { product -> quantities[product.id] ?: 0 }
    val totalRupiah = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

    Scaffold(
        containerColor = SabrinaColors.Cream,
        bottomBar = {
            if (products.isNotEmpty()) {
                CartTotalPanel(
                    itemCount = itemCount,
                    totalRupiah = totalRupiah,
                    onCheckout = onCheckout
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = SabrinaSpacing.X5)
        ) {
            AppPageHeader(
                title = "Keranjang",
                subtitle = "Periksa pilihan minumanmu",
                backDescription = "Kembali ke menu",
                onBack = onBack
            )

            if (products.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Keranjang masih kosong",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.ForestGreen
                    )
                    Text(
                        text = "Pilih minuman dari menu untuk mulai memesan.",
                        modifier = Modifier.padding(top = SabrinaSpacing.X2),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SabrinaColors.MutedText
                    )
                    PrimaryActionButton(
                        text = "Lihat menu",
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = SabrinaSpacing.X4)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = SabrinaSpacing.X2),
                    verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
                ) {
                    items(items = products, key = { product -> product.id }) { product ->
                        CartProductRow(
                            product = product,
                            quantity = quantities[product.id] ?: 0,
                            onAdd = { onAdd(product.id) },
                            onRemove = { onRemove(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartProductRow(
    product: MenuProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    var showRemoveConfirmation by remember(product.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(SabrinaSpacing.X4)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = SabrinaColors.ForestGreen
            )
            Text(
                text = "${formatRupiah(product.priceRupiah)} per item",
                modifier = Modifier.padding(top = SabrinaSpacing.X1),
                style = MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.LeafGreen
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SabrinaSpacing.X2),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Subtotal",
                        style = MaterialTheme.typography.labelMedium,
                        color = SabrinaColors.MutedText
                    )
                    Text(
                        text = formatRupiah(product.priceRupiah * quantity),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SabrinaColors.ForestGreen
                    )
                }
                QuantityStepper(
                    quantity = quantity,
                    onDecrement = {
                        if (quantity <= 1) showRemoveConfirmation = true else onRemove()
                    },
                    onIncrement = onAdd,
                    decrementDescription = if (quantity <= 1) {
                        "Hapus ${product.name} dari keranjang"
                    } else {
                        "Kurangi satu ${product.name}"
                    },
                    incrementDescription = "Tambah satu ${product.name}"
                )
            }
        }
    }

    if (showRemoveConfirmation) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirmation = false },
            title = { Text("Hapus item?") },
            text = { Text("${product.name} akan dihapus dari keranjang.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveConfirmation = false
                        onRemove()
                    }
                ) {
                    Text("Hapus", color = SabrinaColors.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirmation = false }) {
                    Text("Batal", color = SabrinaColors.ForestGreen)
                }
            },
            containerColor = SabrinaColors.Cream
        )
    }
}

@Composable
private fun CartTotalPanel(
    itemCount: Int,
    totalRupiah: Int,
    onCheckout: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = SabrinaSpacing.X5, vertical = SabrinaSpacing.X2),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(SabrinaSpacing.X4),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)
        ) {
            Text(
                text = "$itemCount item di keranjang",
                style = MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.LeafGreen
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total sementara",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = SabrinaColors.ForestGreen
                )
                Text(
                    text = formatRupiah(totalRupiah),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.ForestGreen
                )
            }
            PrimaryActionButton(
                text = "Lanjut ke checkout",
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SabrinaSpacing.X1)
            )
        }
    }
}
git add .
git status --short
git commit -m "style(cart): rapikan keranjang dan stepper"
git push origin frontend