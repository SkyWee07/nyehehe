package com.kelompok1.sabrinajuicemobile.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.kelompok1.sabrinajuicemobile.ui.components.AppPageHeader
import com.kelompok1.sabrinajuicemobile.ui.components.PrimaryActionButton
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaRadius
import com.kelompok1.sabrinajuicemobile.ui.components.SabrinaSpacing
import com.kelompok1.sabrinajuicemobile.ui.theme.SabrinaColors

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSubmit: (register: Boolean, username: String, password: String, name: String, whatsapp: String) -> Unit
) {
    var registering by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var whatsapp by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(containerColor = SabrinaColors.Cream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SabrinaSpacing.X5, vertical = SabrinaSpacing.X3),
            verticalArrangement = Arrangement.spacedBy(SabrinaSpacing.X3)
        ) {
            AppPageHeader(
                title = if (registering) "Buat akun" else "Masuk",
                subtitle = if (registering) "Simpan data akun untuk pesananmu." else "Masuk untuk memesan dan melihat riwayat.",
                backDescription = "Kembali",
                onBack = onBack
            )

            if (registering) {
                AuthTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nama lengkap",
                    keyboardType = KeyboardType.Text
                )
                AuthTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = "Nomor WhatsApp (opsional)",
                    keyboardType = KeyboardType.Phone
                )
            }

            AuthTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                keyboardType = KeyboardType.Ascii
            )
            AuthTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                keyboardType = KeyboardType.Password,
                password = true
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SabrinaRadius.Card),
                colors = CardDefaults.cardColors(containerColor = SabrinaColors.PaleMint)
            ) {
                Text(
                    text = if (registering) "Username 3–30 karakter. Password minimal 8 karakter." else "Sesi disimpan terenkripsi di perangkat ini.",
                    modifier = Modifier.padding(SabrinaSpacing.X4),
                    style = MaterialTheme.typography.bodySmall,
                    color = SabrinaColors.ForestGreen
                )
            }

            val shownError = validationError ?: errorMessage
            if (!shownError.isNullOrBlank()) {
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SabrinaColors.Error
                )
            }

            PrimaryActionButton(
                text = if (isLoading) "Memproses…" else if (registering) "Daftar" else "Masuk",
                onClick = {
                    validationError = when {
                        username.isBlank() -> "Username wajib diisi."
                        password.isBlank() -> "Password wajib diisi."
                        registering && password.length < 8 -> "Password minimal 8 karakter."
                        registering && name.isBlank() -> "Nama lengkap wajib diisi."
                        else -> null
                    }
                    if (validationError == null) {
                        onSubmit(registering, username.trim(), password, name.trim(), whatsapp.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            TextButton(
                onClick = {
                    registering = !registering
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(
                    text = if (registering) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar",
                    color = SabrinaColors.ForestGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(SabrinaSpacing.X2))
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType,
    password: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(SabrinaRadius.Control),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SabrinaColors.ForestGreen,
            unfocusedTextColor = SabrinaColors.ForestGreen,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = SabrinaColors.LeafGreen,
            unfocusedBorderColor = SabrinaColors.MutedText,
            focusedLabelColor = SabrinaColors.LeafGreen,
            unfocusedLabelColor = SabrinaColors.MutedText,
            cursorColor = SabrinaColors.LeafGreen
        )
    )
}
