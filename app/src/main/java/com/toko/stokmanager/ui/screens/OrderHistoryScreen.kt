package com.toko.stokmanager.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.toko.stokmanager.data.Order
import com.toko.stokmanager.util.FileHelper
import com.toko.stokmanager.viewmodel.StokViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    onBack: () -> Unit,
    viewModel: StokViewModel = viewModel()
) {
    val context = LocalContext.current
    val orders by viewModel.orders.collectAsState()
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Order?>(null) }
    var toDelete by remember { mutableStateOf<Order?>(null) }
    val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())

    val filtered = orders.filter {
        it.orderNumber.contains(query, ignoreCase = true) ||
            it.customerName.contains(query, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pesanan", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.material3.OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari no. pesanan / pelanggan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("${filtered.size} pesanan", style = MaterialTheme.typography.bodySmall)

            if (filtered.isEmpty()) {
                Text("Belum ada riwayat pesanan.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { order ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(order.orderNumber, fontWeight = FontWeight.Bold)
                                    Text(order.customerName, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        dateFormat.format(Date(order.createdAt)),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        "Total: ${StokViewModel.formatRupiah(order.total)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { selected = order }) {
                                    Icon(Icons.Default.Share, contentDescription = "Struk")
                                }
                                IconButton(onClick = { toDelete = order }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selected?.let { order ->
        val items = viewModel.parseItems(order)
        val lines = items.map {
            "${it.quantity}x ${it.productName}" to StokViewModel.formatRupiah(it.subtotal)
        }
        val receipt = FileHelper.buildReceipt(
            orderNumber = order.orderNumber,
            customerName = order.customerName,
            lines = lines,
            subtotal = StokViewModel.formatRupiah(order.subtotal),
            discount = StokViewModel.formatRupiah(order.discount),
            total = StokViewModel.formatRupiah(order.total)
        )
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("Struk ${order.orderNumber}") },
            text = { Text(receipt, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(onClick = {
                    context.startActivity(Intent.createChooser(
                        FileHelper.shareReceipt(context, receipt), "Bagikan struk"
                    ))
                    selected = null
                }) { Text("Bagikan") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Tutup") } }
        )
    }

    toDelete?.let { order ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus pesanan?") },
            text = { Text("Pesanan ${order.orderNumber} akan dihapus dari riwayat.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteOrder(order)
                    Toast.makeText(context, "Pesanan dihapus", Toast.LENGTH_SHORT).show()
                    toDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } }
        )
    }
}