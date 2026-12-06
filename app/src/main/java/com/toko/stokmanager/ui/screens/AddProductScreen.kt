package com.toko.stokmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toko.stokmanager.data.Product
import com.toko.stokmanager.viewmodel.StokViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onBack: () -> Unit,
    viewModel: StokViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var pricePerUnit by remember { mutableStateOf("") }
    var pricePerPackage by remember { mutableStateOf("") }
    var stockQuantity by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("pcs") }
    var packageSize by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val decimalRegex = Regex("^\\d*\\.?\\d*$")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Produk Baru", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = "" },
                label = { Text("Nama Produk *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Kategori") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = pricePerUnit,
                onValueChange = { if (it.isEmpty() || it.matches(decimalRegex)) pricePerUnit = it },
                label = { Text("Harga per Satuan *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            OutlinedTextField(
                value = pricePerPackage,
                onValueChange = { if (it.isEmpty() || it.matches(decimalRegex)) pricePerPackage = it },
                label = { Text("Harga per Paket (opsional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = packageSize,
                    onValueChange = { if (it.all(Char::isDigit)) packageSize = it },
                    label = { Text("Isi per Paket") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Satuan") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = stockQuantity,
                onValueChange = { if (it.all(Char::isDigit)) stockQuantity = it },
                label = { Text("Stok Awal *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            if (error.isNotBlank()) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val price = pricePerUnit.toDoubleOrNull()
                    val stock = stockQuantity.toIntOrNull()
                    when {
                        name.isBlank() -> error = "Nama produk wajib diisi"
                        price == null -> error = "Harga per satuan harus angka"
                        stock == null -> error = "Stok awal harus angka"
                        else -> {
                            viewModel.addProduct(
                                Product(
                                    name = name.trim(),
                                    category = category.trim(),
                                    pricePerUnit = price,
                                    pricePerPackage = pricePerPackage.toDoubleOrNull(),
                                    stockQuantity = stock,
                                    unit = unit.ifBlank { "pcs" },
                                    packageSize = packageSize.toIntOrNull()
                                )
                            )
                            focusManager.clearFocus()
                            onBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Produk") }
        }
    }
}