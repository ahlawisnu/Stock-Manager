package com.toko.stokmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String = "",
    val pricePerUnit: Double,
    val pricePerPackage: Double? = null,
    val stockQuantity: Int,
    val unit: String = "pcs",          // pcs, kg, liter, dll
    val packageSize: Int? = null,      // jumlah isi dalam 1 paket
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderNumber: String,
    val customerName: String,
    val customerPhone: String? = null,
    val items: String,                 // JSON dari List<OrderItem>
    val subtotal: Double,
    val discount: Double = 0.0,
    val total: Double,
    val status: String = "completed",  // pending, completed, cancelled
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String? = null
)

data class OrderItem(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val priceType: String = "unit",    // "unit" atau "package"
    val price: Double,
    val subtotal: Double
)

/** Data container untuk fitur backup/restore. */
data class BackupData(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val products: List<Product> = emptyList(),
    val orders: List<Order> = emptyList()
)