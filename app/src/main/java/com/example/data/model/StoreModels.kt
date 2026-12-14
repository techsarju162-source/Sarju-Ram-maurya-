package com.example.data.model

import androidx.compose.runtime.Immutable

enum class ProductCategory(val label: String, val shortLabel: String) {
    ALL("All", "All"),
    MEDICINES("Medicines", "Medicines"),
    DIAGNOSTIC_DEVICES("Diagnostic Devices", "Diagnostics"),
    SURGICAL("Surgical", "Surgical"),
    AYURVEDA("Ayurveda", "Ayurveda"),
    FITNESS("Fitness", "Fitness"),
    BABY_CARE("Baby Care", "Baby Care");

    companion object {
        fun fromLabel(label: String): ProductCategory =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: MEDICINES

        val productCategories: List<ProductCategory>
            get() = entries.filter { it != ALL }
    }
}

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    TOP_RATED("Top Rated")
}

enum class PriceFilter(val label: String, val min: Int, val max: Int) {
    ALL("All Prices", 0, Int.MAX_VALUE),
    UNDER_500("Under ₹500", 0, 499),
    BETWEEN_500_1000("₹500 – ₹1,000", 500, 1000),
    ABOVE_1000("Above ₹1,000", 1001, Int.MAX_VALUE)
}

enum class RatingFilter(val label: String, val minRating: Double) {
    ALL("All Ratings", 0.0),
    FOUR_PLUS("4.0 ★ & above", 4.0),
    FOUR_FIVE_PLUS("4.5 ★ & above", 4.5)
}

enum class DiscountFilter(val label: String, val minDiscount: Int) {
    ALL("All Discounts", 0),
    FORTY_PLUS("40%+ Off", 40),
    FIFTY_PLUS("50%+ Off", 50)
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI("UPI (GPay / PhonePe / Paytm)", "Instant payment & extra fast dispatch"),
    COD("Cash on Delivery", "Pay in cash or UPI at your doorstep"),
    CARD("Credit / Debit Card", "Visa, Mastercard & RuPay accepted")
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    ORDERED("Ordered", 0),
    PACKED("Packed", 1),
    SHIPPED("Shipped", 2),
    DELIVERED("Delivered", 3);

    fun next(): OrderStatus = when (this) {
        ORDERED -> PACKED
        PACKED -> SHIPPED
        SHIPPED -> DELIVERED
        DELIVERED -> DELIVERED
    }

    companion object {
        fun fromLabel(label: String): OrderStatus =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: ORDERED
    }
}

@Immutable
data class OrderLineItem(
    val productId: String,
    val title: String,
    val variant: String,
    val quantity: Int,
    val unitPrice: Int,
    val unitMrp: Int,
    val imageUri: String
)

@Immutable
data class CartLineDisplay(
    val cartItemId: String,
    val productId: String,
    val title: String,
    val category: String,
    val variant: String,
    val quantity: Int,
    val unitPrice: Int,
    val unitMrp: Int,
    val discountPercent: Int,
    val imageUri: String,
    val inStock: Boolean
)

@Immutable
data class AdminMetrics(
    val totalRevenueInr: Int = 0,
    val totalOrdersPlaced: Int = 0,
    val activeProductsCount: Int = 0,
    val pendingDeliveries: Int = 0
)

sealed interface MvsScreen {
    data object Home : MvsScreen
    data class ProductDetail(val productId: String) : MvsScreen
    data object Cart : MvsScreen
    data object Checkout : MvsScreen
    data class OrderConfirmation(val orderId: String) : MvsScreen
    data object Wishlist : MvsScreen
    data object Orders : MvsScreen
    data object AdminDashboard : MvsScreen
}
