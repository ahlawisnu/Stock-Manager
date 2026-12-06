package com.toko.stokmanager.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toko.stokmanager.data.OrderItem
import com.toko.stokmanager.viewmodel.StokViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOrderScreen(
    onBack: () -> Unit,
    viewModel: StokViewModel = viewModel()
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val cart by viewModel.currentOrder.collectAsState()
    val message by viewModel.message.collectAsState()

    var query by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var discountText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    val discount = discountText.toDoubleOrNull() ?: 0.0
    val subtotal = viewModel.calculateSubtotal()
    val total = (subtotal - discount).coerceAtLeast(0.0)
    val decimalRegex = Regex("^\\d*\\.?\\d*$")

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Pesanan", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customer,
                onValueChange = { customer = it },
                label = { Text("Nama pelanggan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("No. telepon (opsional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Produk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari produk") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            val filtered = products.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(product.name, fontWeight = FontWeight.Bold)
                            Text(
                                "Stok ${product.stockQuantity} ${product.unit} • " +
                                    StokViewModel.formatRupiah(product.pricePerUnit) + " / " + product.unit,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    viewModel.addToOrder(
                                        OrderItem(
                                            productId = product.id,
                                            productName = product.name,
                                            quantity = 1,
                                            priceType = "unit",
                                            price = product.pricePerUnit,
                                            subtotal = product.pricePerUnit
                                        )
                                    )
                                }) { Text("Satuan") }

                                if (product.pricePerPackage != null && product.packageSize != null) {
                                    Button(onClick = {
                                        viewModel.addToOrder(
                                            OrderItem(
                                                productId = product.id,
                                                productName = product.name,
                                                quantity = 1,
                                                priceType = "package",
                                                price = product.pricePerPackage,
                                                subtotal = product.pricePerPackage
                                            )
                                        )
                                    }) { Text("Paket ${product.packageSize}") }
                                }
                            }
                        }
                    }
                }
            }

            Divider()
            Text(
                "Keranjang (${cart.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (cart.isEmpty()) {
                Text("Belum ada item.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyColumn(modifier = Modifier.height(130.dp)) {
                    items(cart.size) { index ->
                        val item = cart[index]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.productName + " (" +
                                    (if (item.priceType == "package") "paket" else "satuan") + ")")
                                Text(
                                    "${item.quantity} x ${StokViewModel.formatRupiah(item.price)} = " +
                                        StokViewModel.formatRupiah(item.subtotal),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = {
                                viewModel.updateOrderItemQuantity(index, item.quantity - 1)
                            }) { Icon(Icons.Default.Remove, contentDescription = "Kurangi") }
                            IconButton(onClick = {
                                viewModel.updateOrderItemQuantity(index, item.quantity + 1)
                            }) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
                            IconButton(onClick = { viewModel.removeFromOrder(index) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = discountText,
                onValueChange = { if (it.isEmpty() || it.matches(decimalRegex)) discountText = it },
                label = { Text("Diskon (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (opsional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                "Subtotal: ${StokViewModel.formatRupiah(subtotal)}    Total: ${StokViewModel.formatRupiah(total)}",
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    viewModel.completeOrder(
                        customerName = customer,
                        customerPhone = phone.ifBlank { null },
                        discount = discount,
                        notes = notes.ifBlank { null }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = cart.isNotEmpty()
            ) { Text("Simpan Pesanan") }
        }
    }
}
