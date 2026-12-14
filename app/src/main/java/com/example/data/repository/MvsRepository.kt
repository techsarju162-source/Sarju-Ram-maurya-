package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.InitialCatalog
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.local.WishlistDao
import com.example.data.local.WishlistEntity
import com.example.data.model.AdminMetrics
import com.example.data.model.CartLineDisplay
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class MvsRepository(
    private val context: Context,
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val wishlistDao: WishlistDao,
    private val orderDao: OrderDao
) {
    val products: Flow<List<ProductEntity>> = productDao.observeAllProducts()

    val wishlistIds: Flow<Set<String>> = wishlistDao.observeWishlist()
        .map { list -> list.map { it.productId }.toSet() }

    val orders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()

    val cartLines: Flow<List<CartLineDisplay>> = combine(
        cartDao.observeCartItems(),
        productDao.observeAllProducts()
    ) { cartItems, allProducts ->
        val productMap = allProducts.associateBy { it.id }
        cartItems.mapNotNull { cart ->
            val product = productMap[cart.productId] ?: return@mapNotNull null
            CartLineDisplay(
                cartItemId = cart.id,
                productId = product.id,
                title = product.title,
                category = product.category,
                variant = cart.variant,
                quantity = cart.quantity,
                unitPrice = product.sellingPrice,
                unitMrp = product.mrp,
                discountPercent = product.discountPercent,
                imageUri = product.imageUri,
                inStock = product.inStock
            )
        }
    }

    val adminMetrics: Flow<AdminMetrics> = combine(
        productDao.observeAllProducts(),
        orderDao.observeAllOrders()
    ) { productList, orderList ->
        val activeProducts = productList.count { it.inStock }
        val totalRevenue = orderList.sumOf { it.orderTotal }
        val pendingDeliveries = orderList.count {
            OrderStatus.fromLabel(it.status) != OrderStatus.DELIVERED
        }
        AdminMetrics(
            totalRevenueInr = totalRevenue,
            totalOrdersPlaced = orderList.size,
            activeProductsCount = activeProducts,
            pendingDeliveries = pendingDeliveries
        )
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (productDao.getProductCount() == 0) {
            productDao.insertAll(InitialCatalog.seedProducts())
        }
    }

    fun observeProduct(productId: String): Flow<ProductEntity?> =
        productDao.observeProductById(productId)

    fun observeOrder(orderId: String): Flow<OrderEntity?> =
        orderDao.observeOrderById(orderId)

    suspend fun addToCart(productId: String, variant: String) = withContext(Dispatchers.IO) {
        val key = "${productId}__$variant"
        val existing = cartDao.getCartItemById(key)
        if (existing != null) {
            cartDao.updateQuantity(key, existing.quantity + 1)
        } else {
            cartDao.upsertCartItem(
                CartItemEntity(
                    id = key,
                    productId = productId,
                    variant = variant,
                    quantity = 1
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Int) = withContext(Dispatchers.IO) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(cartItemId)
        } else {
            cartDao.updateQuantity(cartItemId, newQuantity)
        }
    }

    suspend fun removeFromCart(cartItemId: String) = withContext(Dispatchers.IO) {
        cartDao.deleteCartItem(cartItemId)
    }

    suspend fun toggleWishlist(productId: String): Boolean = withContext(Dispatchers.IO) {
        val currentlySaved = wishlistDao.isWishlisted(productId)
        if (currentlySaved) {
            wishlistDao.removeFromWishlist(productId)
            false
        } else {
            wishlistDao.addToWishlist(WishlistEntity(productId = productId))
            true
        }
    }

    suspend fun placeOrder(
        cartItems: List<CartLineDisplay>,
        customerName: String,
        phone: String,
        pincode: String,
        addressLine: String,
        cityState: String,
        paymentMethod: PaymentMethod
    ): String = withContext(Dispatchers.IO) {
        val totalMrpCharges = cartItems.sumOf { it.unitMrp * it.quantity }
        val orderTotal = cartItems.sumOf { it.unitPrice * it.quantity }
        val totalDiscount = (totalMrpCharges - orderTotal).coerceAtLeast(0)
        val lineItems = cartItems.map {
            OrderLineItem(
                productId = it.productId,
                title = it.title,
                variant = it.variant,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
                unitMrp = it.unitMrp,
                imageUri = it.imageUri
            )
        }
        val orderId = "MVS-${(100000..999999).random()}"
        val order = OrderEntity(
            id = orderId,
            itemsJson = serializeOrderItems(lineItems),
            totalProductCharges = totalMrpCharges,
            totalDiscount = totalDiscount,
            orderTotal = orderTotal,
            customerName = customerName.trim(),
            phone = phone.trim(),
            pincode = pincode.trim(),
            addressLine = addressLine.trim(),
            cityState = cityState.trim(),
            paymentMethod = paymentMethod.label,
            status = OrderStatus.ORDERED.label,
            createdAt = System.currentTimeMillis()
        )
        orderDao.insertOrder(order)
        cartDao.clearCart()
        orderId
    }

    suspend fun advanceOrderStatus(orderId: String, currentStatus: String) = withContext(Dispatchers.IO) {
        val next = OrderStatus.fromLabel(currentStatus).next()
        orderDao.updateOrderStatus(orderId, next.label)
    }

    suspend fun upsertProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        val calculatedDiscount = if (product.mrp > product.sellingPrice && product.mrp > 0) {
            (((product.mrp - product.sellingPrice) * 100.0) / product.mrp).toInt().coerceIn(0, 99)
        } else {
            0
        }
        productDao.upsertProduct(product.copy(discountPercent = calculatedDiscount))
    }

    suspend fun deleteProduct(productId: String) = withContext(Dispatchers.IO) {
        productDao.deleteProductById(productId)
        cartDao.deleteByProductId(productId)
        wishlistDao.removeFromWishlist(productId)
    }

    suspend fun persistPickedImageToAppStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val dest = File(dir, "prod_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }

    companion object {
        fun serializeOrderItems(items: List<OrderLineItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject().apply {
                    put("productId", item.productId)
                    put("title", item.title)
                    put("variant", item.variant)
                    put("quantity", item.quantity)
                    put("unitPrice", item.unitPrice)
                    put("unitMrp", item.unitMrp)
                    put("imageUri", item.imageUri)
                }
                array.put(obj)
            }
            return array.toString()
        }

        fun parseOrderItems(json: String): List<OrderLineItem> {
            return runCatching {
                val array = JSONArray(json)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        add(
                            OrderLineItem(
                                productId = obj.optString("productId"),
                                title = obj.optString("title"),
                                variant = obj.optString("variant"),
                                quantity = obj.optInt("quantity", 1),
                                unitPrice = obj.optInt("unitPrice", 0),
                                unitMrp = obj.optInt("unitMrp", 0),
                                imageUri = obj.optString("imageUri")
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
