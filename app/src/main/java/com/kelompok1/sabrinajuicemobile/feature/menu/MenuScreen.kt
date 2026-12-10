package com.kelompok1.sabrinajuicemobile.feature.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok1.sabrinajuicemobile.feature.menu.ShopInfo
import com.kelompok1.sabrinajuicemobile.ui.components.DemoBanner
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.QuantityStepper
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors
import com.kelompok1.sabrinajuicemobile.domain.model.MenuProduct
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MenuScreen(
    products: List<MenuProduct>,
    quantities: Map<String, Int>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenCart: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    dataSourceLabel: String?,
    onRetry: () -> Unit,
    onUseDemoData: () -> Unit,
    accountActionLabel: String = "Masuk / daftar",
    onAccountAction: () -> Unit = {}
) {
    val categories = listOf("Semua", "Teh", "Jeruk", "Jus Buah", "Susu", "Spesial")

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Semua") }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val matchesCategory = selectedCategory == "Semua" || product.category == selectedCategory
            val query = searchQuery.trim()
            val matchesSearch = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    val cartItemCount = quantities.values.sum()
    val cartTotal = products.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

    Scaffold(
        containerColor = SabrinaColors.Cream,
        bottomBar = {
            if (cartItemCount > 0) {
                CartSummaryBar(
                    itemCount = cartItemCount,
                    totalRupiah = cartTotal,
                    onClick = onOpenCart
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = SabrinaSpacing.X5,
                top = SabrinaSpacing.X4,
                end = SabrinaSpacing.X5,
                // Scaffold reserves the bottom-bar area; this extra space keeps the last card clear.
                bottom = SabrinaSpacing.X4
            ),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            item { MenuHero() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Akun pelanggan", color = SabrinaColors.ForestGreen, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = onAccountAction) {
                        Text(accountActionLabel, color = SabrinaColors.LeafGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                ProductSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    onClear = { searchQuery = "" }
                )
            }

            item {
                CategorySelector(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = SabrinaSpacing.X1),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Menu untukmu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SabrinaColors.ForestGreen
                        )
                        Text(
                            text = "${filteredProducts.size} pilihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = SabrinaColors.LeafGreen
                        )
                    }
                    dataSourceLabel?.let { label -> DemoBanner(label = label) }
                }
            }

            if (isLoading) {
                item { MenuLoadingCard() }
            } else if (errorMessage != null && products.isEmpty()) {
                item {
                    MenuLoadErrorCard(
                        message = errorMessage,
                        onRetry = onRetry,
                        onUseDemoData = onUseDemoData
                    )
                }
            } else {
                if (errorMessage != null) {
                    item { MenuDemoWarningCard(onRetry = onRetry) }
                }

                if (filteredProducts.isEmpty()) {
                    item { EmptySearchResult() }
                } else {
                    items(items = filteredProducts, key = { product -> product.id }) { product ->
                        MenuProductCard(
                            product = product,
                            quantity = quantities[product.id] ?: 0,
                            onAdd = { onAdd(product.id) },
                            onRemove = { onRemove(product.id) }
                        )
                    }
                }
            }

            item { StoreInformationCard() }
            item {
                Text(
                    text = when {
                        errorMessage != null && products.isNotEmpty() ->
                            "Koneksi server gagal. Menu yang tampil adalah data contoh lokal."
                        dataSourceLabel == "DATA API" ->
                            "Menu dimuat dari server Sabrina Juice."
                        dataSourceLabel == "DEMO LOKAL" ->
                            "Menu yang tampil adalah data contoh lokal."
                        else -> "Menu sedang dimuat dari server."
                    },
                    modifier = Modifier.padding(horizontal = SabrinaSpacing.X1),
                    style = MaterialTheme.typography.bodySmall,
                    color = SabrinaColors.MutedText
                )
            }
        }
    }
}

@Composable
private fun MenuLoadingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SabrinaSpacing.X4),
            horizontalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = SabrinaColors.LeafGreen,
                strokeWidth = 2.dp
            )
            Text(
                text = "Memuat menu dari server...",
                style = MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.ForestGreen
            )
        }
    }
}

@Composable
private fun MenuLoadErrorCard(
    message: String,
    onRetry: () -> Unit,
    onUseDemoData: () -> Unit
) {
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
                text = "Menu belum dapat dimuat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.ForestGreen
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.MutedText
            )
            PrimaryActionButton(
                text = "Coba lagi",
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(
                onClick = onUseDemoData,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Gunakan data demo lokal", color = SabrinaColors.ForestGreen)
            }
        }
    }
}

@Composable
private fun MenuDemoWarningCard(onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleCoral)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = SabrinaSpacing.X4, top = SabrinaSpacing.X2, bottom = SabrinaSpacing.X2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Server tidak terhubung; memakai data demo.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = SabrinaColors.ForestGreen
            )
            TextButton(onClick = onRetry) {
                Text("Coba lagi", color = SabrinaColors.ForestGreen)
            }
        }
    }
}

@Composable
private fun MenuHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(SabrinaColors.ForestGreen, SabrinaColors.LeafGreen)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.TopEnd)
                .padding(SabrinaSpacing.X3)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )
        Box(
            modifier = Modifier
                .size(78.dp)
                .align(Alignment.BottomEnd)
                .padding(SabrinaSpacing.X2)
                .clip(CircleShape)
                .background(SabrinaColors.MintGreen.copy(alpha = 0.30f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SabrinaSpacing.X5, vertical = SabrinaSpacing.X5)
        ) {
            Text(
                text = "SABRINA JUICE",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.90f)
            )
            Spacer(modifier = Modifier.height(SabrinaSpacing.X2))
            Text(
                text = "Segarkan harimu.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Pilih minuman favoritmu dari menu kami.",
                modifier = Modifier.padding(top = SabrinaSpacing.X1),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(SabrinaSpacing.X4))
            Text(
                text = "BUKA  •  ${ShopInfo.operatingHours}",
                modifier = Modifier
                    .clip(RoundedCornerShape(SabrinaRadius.Pill))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(horizontal = SabrinaSpacing.X3, vertical = 7.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ProductSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Cari minuman") },
        placeholder = { Text("Ketik nama produk") },
        singleLine = true,
        shape = RoundedCornerShape(SabrinaRadius.Control),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        trailingIcon = {
            if (value.isNotEmpty()) {
                TextButton(
                    onClick = onClear,
                    contentPadding = PaddingValues(horizontal = SabrinaSpacing.X2)
                ) {
                    Text("Hapus", color = SabrinaColors.ForestGreen)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SabrinaColors.ForestGreen,
            unfocusedTextColor = SabrinaColors.ForestGreen,
            focusedBorderColor = SabrinaColors.LeafGreen,
            unfocusedBorderColor = SabrinaColors.MutedText,
            focusedLabelColor = SabrinaColors.LeafGreen,
            unfocusedLabelColor = SabrinaColors.MutedText,
            focusedPlaceholderColor = SabrinaColors.MutedText,
            unfocusedPlaceholderColor = SabrinaColors.MutedText,
            cursorColor = SabrinaColors.LeafGreen,
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White
        )
    )
}

@Composable
private fun CategorySelector(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)) {
        Text(
            text = "Kategori",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = SabrinaColors.ForestGreen
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(SabrinaSpacing.X2)) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category) },
                    shape = RoundedCornerShape(SabrinaRadius.Pill),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        labelColor = SabrinaColors.ForestGreen,
                        selectedContainerColor = SabrinaColors.PaleMint,
                        selectedLabelColor = SabrinaColors.ForestGreen
                    )
                )
            }
        }
    }
}

@Composable
private fun EmptySearchResult() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SabrinaSpacing.X5, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Belum ada yang cocok",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.ForestGreen
            )
            Text(
                text = "Coba kata pencarian atau kategori lain.",
                modifier = Modifier.padding(top = SabrinaSpacing.X1),
                style = MaterialTheme.typography.bodyMedium,
                color = SabrinaColors.LeafGreen
            )
        }
    }
}

@Composable
private fun MenuProductCard(
    product: MenuProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(SabrinaSpacing.X3)) {
            ProductArtworkPlaceholder(category = product.category)
            Column(
                modifier = Modifier.padding(
                    start = SabrinaSpacing.X1,
                    top = SabrinaSpacing.X3,
                    end = SabrinaSpacing.X1,
                    bottom = SabrinaSpacing.X1
                )
            ) {
                Text(
                    text = product.category.uppercase(Locale.forLanguageTag("id-ID")),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.LeafGreen
                )
                Text(
                    text = product.name,
                    modifier = Modifier.padding(top = SabrinaSpacing.X1),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = SabrinaColors.ForestGreen
                )
                Text(
                    text = product.description,
                    modifier = Modifier.padding(top = SabrinaSpacing.X1),
                    style = MaterialTheme.typography.bodySmall,
                    color = SabrinaColors.MutedText
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = SabrinaSpacing.X3),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Harga",
                            style = MaterialTheme.typography.labelSmall,
                            color = SabrinaColors.LeafGreen
                        )
                        Text(
                            text = formatRupiah(product.priceRupiah),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SabrinaColors.ForestGreen
                        )
                    }
                    ProductQuantityControl(
                        product = product,
                        quantity = quantity,
                        onAdd = onAdd,
                        onRemove = onRemove
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductArtworkPlaceholder(category: String) {
    val artworkColors = when (category) {
        "Teh" -> listOf(SabrinaColors.TeaArtworkStart, SabrinaColors.TeaArtworkEnd)
        "Jeruk" -> listOf(SabrinaColors.CitrusArtworkStart, SabrinaColors.CitrusArtworkEnd)
        "Susu" -> listOf(SabrinaColors.MilkArtworkStart, SabrinaColors.MilkArtworkEnd)
        "Spesial" -> listOf(SabrinaColors.SpecialArtworkStart, SabrinaColors.SpecialArtworkEnd)
        else -> listOf(SabrinaColors.FruitArtworkStart, SabrinaColors.FruitArtworkEnd)
    }
    val drinkSymbol = when (category) {
        "Teh" -> "🧋"
        "Jeruk" -> "🍊"
        "Susu" -> "🥛"
        else -> "🥤"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(SabrinaRadius.Card))
            .background(Brush.linearGradient(artworkColors)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .align(Alignment.CenterEnd)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.28f))
        )
        Text(text = drinkSymbol, fontSize = 52.sp)
    }
}

@Composable
private fun ProductQuantityControl(
    product: MenuProduct,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    when {
        !product.isAvailable -> {
            Text(
                text = "Habis",
                modifier = Modifier
                    .clip(RoundedCornerShape(SabrinaRadius.Pill))
                    .background(SabrinaColors.PaleCoral)
                    .padding(horizontal = SabrinaSpacing.X3, vertical = SabrinaSpacing.X2),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.Error
            )
        }
        quantity == 0 -> {
            PrimaryActionButton(text = "Tambah", onClick = onAdd)
        }
        else -> {
            QuantityStepper(
                quantity = quantity,
                onDecrement = onRemove,
                onIncrement = onAdd,
                decrementDescription = "Kurangi satu ${product.name}",
                incrementDescription = "Tambah satu ${product.name}"
            )
        }
    }
}

@Composable
private fun StoreInformationCard() {
    val contactIsPlaceholder = ShopInfo.whatsappNumber == ShopInfo.whatsappPlaceholder
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
    ) {
        Column(
            modifier = Modifier.padding(SabrinaSpacing.X4),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            Text(
                text = "Informasi toko",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SabrinaColors.ForestGreen
            )
            StoreInfoRow(label = "Jam operasional", value = ShopInfo.operatingHours)
            StoreInfoRow(
                label = "WhatsApp",
                value = if (contactIsPlaceholder) "Nomor belum ditambahkan" else ShopInfo.whatsappNumber
            )
            Text(
                text = "Kontak toko akan ditampilkan setelah nomor WhatsApp diatur.",
                style = MaterialTheme.typography.bodySmall,
                color = SabrinaColors.LeafGreen
            )
        }
    }
}

@Composable
private fun StoreInfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SabrinaRadius.Card))
            .background(Color.White.copy(alpha = 0.82f))
            .padding(horizontal = SabrinaSpacing.X3, vertical = SabrinaSpacing.X2)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SabrinaColors.LeafGreen
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = SabrinaSpacing.X1),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = SabrinaColors.ForestGreen,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CartSummaryBar(
    itemCount: Int,
    totalRupiah: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SabrinaSpacing.X4, vertical = SabrinaSpacing.X2),
        shape = RoundedCornerShape(SabrinaRadius.Card),
        colors = CardDefaults.cardColors(containerColor = SabrinaColors.ForestGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SabrinaSpacing.X4, vertical = SabrinaSpacing.X3),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$itemCount item di keranjang",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Text(
                    text = formatRupiah(totalRupiah),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(SabrinaRadius.Control),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = SabrinaColors.ForestGreen
                )
            ) {
                Text("Keranjang", fontWeight = FontWeight.Bold)
            }
        }
    }
}

internal fun formatRupiah(amount: Int): String {
    val formattedNumber = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(amount)
    return "Rp $formattedNumber"
}
