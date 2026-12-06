package com.toko.stokmanager.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.toko.stokmanager.data.AppDatabase
import com.toko.stokmanager.data.BackupData
import com.toko.stokmanager.data.Order
import com.toko.stokmanager.data.OrderItem
import com.toko.stokmanager.data.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StokViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val productDao = database.productDao()
    private val orderDao = database.orderDao()
    private val gson = Gson()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    private val _currentOrder = MutableStateFlow<List<OrderItem>>(emptyList())
    val currentOrder: StateFlow<List<OrderItem>> = _currentOrder

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        loadProducts()
        loadOrders()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            productDao.getAllProducts().collect { _products.value = it }
        }
    }

    private fun loadOrders() {
        viewModelScope.launch {
            orderDao.getAllOrders().collect { _orders.value = it }
        }
    }

    fun consumeMessage() { _message.value = null }
    fun notify(text: String) { _message.value = text }

    // ---------- Produk ----------
    fun addProduct(product: Product) {
        viewModelScope.launch {
            productDao.insertProduct(product)
            notify("Produk '${product.name}' ditambahkan")
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            productDao.updateProduct(product)
            notify("Produk '${product.name}' diperbarui")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
            notify("Produk '${product.name}' dihapus")
        }
    }

    // ---------- Keranjang pesanan ----------
    fun addToOrder(item: OrderItem) {
        val current = _currentOrder.value.toMutableList()
        val index = current.indexOfFirst { it.productId == item.productId && it.priceType == item.priceType }
        if (index != -1) {
            val old = current[index]
            val newQty = old.quantity + item.quantity
            current[index] = old.copy(quantity = newQty, subtotal = newQty * old.price)
        } else {
            current.add(item)
        }
        _currentOrder.value = current
    }

    fun updateOrderItemQuantity(index: Int, newQty: Int) {
        val current = _currentOrder.value.toMutableList()
        if (index in current.indices) {
            if (newQty <= 0) current.removeAt(index)
            else {
                val item = current[index]
                current[index] = item.copy(quantity = newQty, subtotal = newQty * item.price)
            }
            _currentOrder.value = current
        }
    }

    fun removeFromOrder(index: Int) {
        val current = _currentOrder.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _currentOrder.value = current
        }
    }

    fun clearOrder() { _currentOrder.value = emptyList() }

    fun calculateSubtotal(): Double = _currentOrder.value.sumOf { it.subtotal }

    fun calculateTotal(discount: Double): Double = (calculateSubtotal() - discount).coerceAtLeast(0.0)

    fun generateOrderNumber(): String {
        val format = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault())
        return "ORD-${format.format(Date())}"
    }

    fun completeOrder(customerName: String, customerPhone: String?, discount: Double, notes: String?) {
        viewModelScope.launch {
            val items = _currentOrder.value
            if (items.isEmpty()) {
                notify("Keranjang masih kosong")
                return@launch
            }
            val subtotal = calculateSubtotal()
            val total = calculateTotal(discount)
            val order = Order(
                orderNumber = generateOrderNumber(),
                customerName = customerName.ifBlank { "Pelanggan" },
                customerPhone = customerPhone?.ifBlank { null },
                items = gson.toJson(items),
                subtotal = subtotal,
                discount = discount,
                total = total,
                status = "completed",
                notes = notes?.ifBlank { null }
            )
            orderDao.insertOrder(order)
            items.forEach { productDao.decreaseStock(it.productId, it.quantity) }
            clearOrder()
            notify("Pesanan ${order.orderNumber} berhasil disimpan (${formatRupiah(total)})")
        }
    }

    // ---------- Riwayat ----------
    fun deleteOrder(order: Order) {
        viewModelScope.launch { orderDao.deleteOrder(order.id) }
    }

    fun parseItems(order: Order): List<OrderItem> = try {
        val type = object : TypeToken<List<OrderItem>>() {}.type
        gson.fromJson<List<OrderItem>>(order.items, type) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    // ---------- Backup / Restore ----------
    suspend fun exportData(): BackupData = withContext(Dispatchers.IO) {
        BackupData(products = _products.value, orders = _orders.value)
    }

    fun restoreData(data: BackupData, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    productDao.deleteAllProducts()
                    orderDao.deleteAllOrders()
                    productDao.insertProducts(data.products)
                    orderDao.insertOrders(data.orders)
                }
                notify("Restore berhasil: ${data.products.size} produk, ${data.orders.size} pesanan")
                onDone(true)
            } catch (e: Exception) {
                notify("Restore gagal: ${e.localizedMessage}")
                onDone(false)
            }
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            if (_products.value.isNotEmpty()) {
                notify("Data sudah ada, tidak menambah contoh")
                return@launch
            }
            val samples = listOf(
                Product(name = "Kopi Sachet", category = "Minuman", pricePerUnit = 2000.0,
                    pricePerPackage = 18000.0, stockQuantity = 120, unit = "pcs", packageSize = 10),
                Product(name = "Air Mineral 600ml", category = "Minuman", pricePerUnit = 4000.0,
                    stockQuantity = 60, unit = "botol"),
                Product(name = "Roti Tawar", category = "Makanan", pricePerUnit = 15000.0,
                    stockQuantity = 24, unit = "bungkus")
            )
            samples.forEach { productDao.insertProduct(it) }
            notify("3 produk contoh ditambahkan")
        }
    }

    companion object {
        fun formatRupiah(value: Double): String =
            "Rp " + String.format(Locale("id", "ID"), "%,.0f", value).replace(',', '.')
    }
}