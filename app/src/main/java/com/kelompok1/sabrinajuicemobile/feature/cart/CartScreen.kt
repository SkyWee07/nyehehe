package com.kelompok1.sabrinajuicemobile.feature.cart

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.feature.menu.MenuProduct
import com.kelompok1.sabrinajuicemobile.feature.menu.formatRupiah

private val CartForestGreen = Color(0xFF1B4332)
private val CartLeafGreen = Color(0xFF2D6A4F)
private val CartCream = Color(0xFFFFFAF5)

@Composable
fun CartScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    onBack: () -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onCheckout: () -> Unit
) {
    val itemCount = products.sumOf { product ->
        quantities[product.id] ?: 0
    }

    val totalRupiah = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

    Scaffold(containerColor = CartCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Menu", color = CartForestGreen)
                }

                Text(
                    text = "Keranjang",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = CartForestGreen
                )
            }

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
                        style = MaterialTheme.typography.titleMedium,
                        color = CartForestGreen
                    )

                    Button(
                        onClick = onBack,
                        modifier = Modifier.padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CartForestGreen
                        )
                    ) {
                        Text("Kembali ke menu")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = products,
                        key = { product -> product.id }
                    ) { product ->
                        CartProductRow(
                            product = product,
                            quantity = quantities[product.id] ?: 0,
                            onAdd = { onAdd(product.id) },
                            onRemove = { onRemove(product.id) }
                        )
                    }
                }

                CartTotalPanel(
                    itemCount = itemCount,
                    totalRupiah = totalRupiah,
                    onCheckout = onCheckout
                )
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = CartForestGreen
            )

            Text(
                text = "${formatRupiah(product.priceRupiah)} per item",
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = CartLeafGreen
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subtotal: ${
                        formatRupiah(product.priceRupiah * quantity)
                    }",
                    style = MaterialTheme.typography.labelLarge,
                    color = CartForestGreen
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onRemove) {
                        Text("−", color = CartForestGreen)
                    }

                    Text(
                        text = quantity.toString(),
                        color = CartForestGreen,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = onAdd) {
                        Text("+", color = CartForestGreen)
                    }
                }
            }
        }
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
            .padding(top = 8.dp, bottom = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$itemCount item di keranjang",
                style = MaterialTheme.typography.bodyMedium,
                color = CartLeafGreen
            )

            Text(
                text = "Total sementara",
                style = MaterialTheme.typography.titleMedium,
                color = CartForestGreen
            )

            Text(
                text = formatRupiah(totalRupiah),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CartForestGreen
            )

            Button(
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CartForestGreen
                )
            ) {
                Text("Lanjut ke checkout")
            }
        }
    }
}