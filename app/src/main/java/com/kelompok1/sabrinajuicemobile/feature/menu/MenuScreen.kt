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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextButtonDefaults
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
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

private val ForestGreen = Color(0xFF1B4332)
private val LeafGreen = Color(0xFF2D6A4F)
private val MintGreen = Color(0xFF52B788)
private val Cream = Color(0xFFFFFAF5)
private val Coral = Color(0xFFF4845F)
private val PaleMint = Color(0xFFE8F5EE)

@Composable
fun MenuScreen(
    quantities: Map<String, Int>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    val categories = listOf(
        "Semua",
        "Teh",
        "Jeruk",
        "Jus Buah",
        "Susu",
        "Spesial"
    )

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Semua") }

    val filteredProducts = remember(searchQuery, selectedCategory) {
        mockMenuProducts.filter { product ->
            val matchesCategory =
                selectedCategory == "Semua" ||
                        product.category == selectedCategory

            val query = searchQuery.trim()
            val matchesSearch =
                query.isBlank() ||
                        product.name.contains(query, ignoreCase = true) ||
                        product.description.contains(query, ignoreCase = true)

            matchesCategory && matchesSearch
        }
    }

    val cartItemCount = quantities.values.sum()
    val cartTotal = mockMenuProducts.sumOf { product ->
        product.priceRupiah * (quantities[product.id] ?: 0)
    }

    Scaffold(
        containerColor = Cream,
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
                start = 18.dp,
                top = 16.dp,
                end = 18.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MenuHero()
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
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Menu untukmu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )

                        Text(
                            text = "${filteredProducts.size} pilihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = LeafGreen
                        )
                    }

                    Text(
                        text = "DATA CONTOH",
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PaleMint)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestGreen
                    )
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptySearchResult()
                }
            } else {
                items(
                    items = filteredProducts,
                    key = { product -> product.id }
                ) { product ->
                    MenuProductCard(
                        product = product,
                        quantity = quantities[product.id] ?: 0,
                        onAdd = { onAdd(product.id) },
                        onRemove = { onRemove(product.id) }
                    )
                }
            }

            item {
                StoreInformationCard()
            }

            item {
                Text(
                    text = "Menu dan ketersediaan pada prototipe ini masih menggunakan data contoh.",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = LeafGreen
                )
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
                brush = Brush.linearGradient(
                    colors = listOf(ForestGreen, LeafGreen)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        )

        Box(
            modifier = Modifier
                .size(78.dp)
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .clip(CircleShape)
                .background(MintGreen.copy(alpha = 0.30f))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Text(
                text = "SABRINA JUICE",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.82f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Segarkan harimu.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Pilih minuman favoritmu dari menu kami.",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.90f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "BUKA  •  ${ShopInfo.operatingHours}",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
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
        shape = RoundedCornerShape(18.dp),
        trailingIcon = {
            if (value.isNotEmpty()) {
                TextButton(
                    onClick = onClear,
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("Hapus")
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LeafGreen,
            focusedLabelColor = LeafGreen,
            cursorColor = LeafGreen,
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Kategori",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = ForestGreen
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        labelColor = ForestGreen,
                        selectedContainerColor = MintGreen.copy(alpha = 0.28f),
                        selectedLabelColor = ForestGreen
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Belum ada yang cocok",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Text(
                text = "Coba kata pencarian atau kategori lain.",
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = LeafGreen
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            ProductArtworkPlaceholder(
                category = product.category,
                productName = product.name
            )

            Column(
                modifier = Modifier.padding(
                    start = 4.dp,
                    top = 12.dp,
                    end = 4.dp,
                    bottom = 4.dp
                )
            ) {
                Text(
                    text = product.category.uppercase(Locale("id", "ID")),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LeafGreen
                )

                Text(
                    text = product.name,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Text(
                    text = product.description,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF575757)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Harga",
                            style = MaterialTheme.typography.labelSmall,
                            color = LeafGreen
                        )

                        Text(
                            text = formatRupiah(product.priceRupiah),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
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
private fun ProductArtworkPlaceholder(
    category: String,
    productName: String
) {
    val artworkColors = when (category) {
        "Teh" -> listOf(Color(0xFFB7D9A8), Color(0xFFE6F0C9))
        "Jeruk" -> listOf(Color(0xFFF6B46B), Color(0xFFFFE0A8))
        "Susu" -> listOf(Color(0xFFE7D8B9), Color(0xFFFFF0D7))
        "Spesial" -> listOf(Color(0xFFF49B7B), Color(0xFFFFD1A8))
        else -> listOf(Color(0xFF8ECF9B), Color(0xFFD7EAB0))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(artworkColors))
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.28f))
        )

        Box(
            modifier = Modifier
                .size(62.dp)
                .align(Alignment.CenterEnd)
                .padding(end = 34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.38f))
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = "AREA FOTO PRODUK",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ForestGreen.copy(alpha = 0.76f)
            )

            Text(
                text = productName,
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        }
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
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFFFE9E2))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9C3D2A)
            )
        }

        quantity == 0 -> {
            Button(
                onClick = onAdd,
                contentPadding = PaddingValues(
                    horizontal = 18.dp,
                    vertical = 10.dp
                ),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen
                )
            ) {
                Text(
                    text = "Tambah",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier.semantics {
                        contentDescription = "Kurangi satu ${product.name}"
                    },
                    colors = TextButtonDefaults.textButtonColors(
                        contentColor = ForestGreen
                    )
                ) {
                    Text(
                        text = "−",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Text(
                    text = quantity.toString(),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                TextButton(
                    onClick = onAdd,
                    modifier = Modifier.semantics {
                        contentDescription = "Tambah satu ${product.name}"
                    },
                    colors = TextButtonDefaults.textButtonColors(
                        contentColor = ForestGreen
                    )
                ) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreInformationCard() {
    val contactIsPlaceholder =
        ShopInfo.whatsappNumber == ShopInfo.whatsappPlaceholder

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PaleMint)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Informasi toko",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGarchlinux SabrinaJuice]$ git branch --show-current
            frontend
            [skyy@archlinux SabrinaJuice]$ git status
            On branch frontend
            Your branch is up to date with 'origin/frontend'.

            Changes to be committed:
            (use "git restore --staged <file>..." to unstage)
            new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/CustomerApp.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/cart/CartScreen.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/checkout/CheckoutNotSentScreen.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/checkout/CheckoutScreen.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/MenuMockData.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/MenuScreen.kt
                    new file:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/ShopInfo.kt

                    Changes not staged for commit:
            (use "git add <file>..." to update what will be committed)
            (use "git restore <file>..." to discard changes in working directory)
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/CustomerApp.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/MainActivity.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/cart/CartScreen.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/checkout/CheckoutNotSentScreen.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/checkout/CheckoutScreen.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/MenuMockData.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/MenuScreen.kt
            modified:   app/src/main/java/com/kelompok1/sabrinajuicemobile/feature/menu/ShopInfo.kt

            Untracked files:
            (use "git add <file>..." to include in what will be committed)
            .idea/deviceManager.xml

            [skyy@archlinux SabrinaJuice]$ reen
            )

            StoreInfoRow(
                label = "Jam operasional",
                value = ShopInfo.operatingHours
            )

            StoreInfoRow(
                label = "WhatsApp",
                value = if (contactIsPlaceholder) {
                    "Nomor belum ditambahkan"
                } else {
                    ShopInfo.whatsappNumber
                }
            )

            Text(
                text = "Kontak toko akan ditampilkan setelah nomor WhatsApp diatur.",
                style = MaterialTheme.typography.bodySmall,
                color = LeafGreen
            )
        }
    }
}

@Composable
private fun StoreInfoRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.72f))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LeafGreen
        )

        Text(
            text = value,
            modifier = Modifier.padding(top = 3.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = ForestGreen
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$itemCount item di keranjang",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.82f)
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
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = ForestGreen
                )
            ) {
                Text(
                    text = "Keranjang",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

internal fun formatRupiah(amount: Int): String {
    val formattedNumber =
        NumberFormat.getIntegerInstance(Locale("id", "ID")).format(amount)

    return "Rp $formattedNumber"
}