package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val sellingPrice: Int,
    val mrp: Int,
    val discountPercent: Int,
    val rating: Double,
    val reviewCount: Int,
    val freeDelivery: Boolean,
    val verifiedMedical: Boolean,
    val inStock: Boolean,
    val stockQuantity: Int,
    val description: String,
    val variantsCsv: String,
    val imageUri: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val variant: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val itemsJson: String,
    val totalProductCharges: Int,
    val totalDiscount: Int,
    val orderTotal: Int,
    val customerName: String,
    val phone: String,
    val pincode: String,
    val addressLine: String,
    val cityState: String,
    val paymentMethod: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)
