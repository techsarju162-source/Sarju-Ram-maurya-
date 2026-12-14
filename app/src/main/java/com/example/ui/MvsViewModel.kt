package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.model.AdminMetrics
import com.example.data.model.CartLineDisplay
import com.example.data.model.DiscountFilter
import com.example.data.model.MvsScreen
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceFilter
import com.example.data.model.ProductCategory
import com.example.data.model.RatingFilter
import com.example.data.model.SortOption
import com.example.data.repository.MvsRepository
import com.example.ui.util.formatInr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class FilterState(
    val searchQuery: String = "",
    val category: ProductCategory = ProductCategory.ALL,
    val sortOption: SortOption = SortOption.RELEVANCE,
    val priceFilter: PriceFilter = PriceFilter.ALL,
    val ratingFilter: RatingFilter = RatingFilter.ALL,
    val discountFilter: DiscountFilter = DiscountFilter.ALL
)

class MvsViewModel(private val repository: MvsRepository) : ViewModel() {

    private val _screenStack = MutableStateFlow<List<MvsScreen>>(listOf(MvsScreen.Home))
    val currentScreen: StateFlow<MvsScreen> = _screenStack
        .map { it.lastOrNull() ?: MvsScreen.Home }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MvsScreen.Home)

    val canNavigateBack: StateFlow<Boolean> = _screenStack
        .map { it.size > 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val allProducts: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        repository.products,
        _filterState
    ) { products, filter ->
        val query = filter.searchQuery.trim()
        val filtered = products.filter { item ->
            val matchesSearch = query.isEmpty() ||
                item.title.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.description.contains(query, ignoreCase = true)

            val matchesCategory = filter.category == ProductCategory.ALL ||
                item.category.equals(filter.category.label, ignoreCase = true)

            val matchesPrice = item.sellingPrice in filter.priceFilter.min..filter.priceFilter.max
            val matchesRating = item.rating >= filter.ratingFilter.minRating
            val matchesDiscount = item.discountPercent >= filter.discountFilter.minDiscount

            matchesSearch && matchesCategory && matchesPrice && matchesRating && matchesDiscount
        }

        when (filter.sortOption) {
            SortOption.RELEVANCE -> filtered
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.sellingPrice }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.sellingPrice }
            SortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartLines: StateFlow<List<CartLineDisplay>> = repository.cartLines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItemCount: StateFlow<Int> = cartLines
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val wishlistIds: StateFlow<Set<String>> = repository.wishlistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val wishlistProducts: StateFlow<List<ProductEntity>> = combine(
        repository.products,
        repository.wishlistIds
    ) { products, ids ->
        products.filter { it.id in ids }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminMetrics: StateFlow<AdminMetrics> = repository.adminMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminMetrics())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeProduct(productId: String): Flow<ProductEntity?> =
        repository.observeProduct(productId)

    fun observeOrder(orderId: String): Flow<OrderEntity?> =
        repository.observeOrder(orderId)

    fun navigateTo(screen: MvsScreen) {
        _screenStack.update { stack ->
            if (stack.lastOrNull() == screen) stack else stack + screen
        }
    }

    fun switchTopLevel(screen: MvsScreen) {
        _screenStack.value = if (screen == MvsScreen.Home) {
            listOf(MvsScreen.Home)
        } else {
            listOf(MvsScreen.Home, screen)
        }
    }

    fun navigateBack() {
        _screenStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else stack
        }
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory) {
        _filterState.update { it.copy(category = category) }
    }

    fun updateSort(sortOption: SortOption) {
        _filterState.update { it.copy(sortOption = sortOption) }
    }

    fun updatePriceFilter(priceFilter: PriceFilter) {
        _filterState.update { it.copy(priceFilter = priceFilter) }
    }

    fun updateRatingFilter(ratingFilter: RatingFilter) {
        _filterState.update { it.copy(ratingFilter = ratingFilter) }
    }

    fun updateDiscountFilter(discountFilter: DiscountFilter) {
        _filterState.update { it.copy(discountFilter = discountFilter) }
    }

    fun clearAllFilters() {
        _filterState.value = FilterState()
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun addToCart(product: ProductEntity, variant: String, openCartAfter: Boolean = false) {
        if (!product.inStock) {
            emitToast("This item is currently out of stock")
            return
        }
        viewModelScope.launch {
            repository.addToCart(product.id, variant)
            if (openCartAfter) {
                navigateTo(MvsScreen.Cart)
            } else {
                emitToast("Added to Cart • ${formatInr(product.sellingPrice)}")
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQuantity)
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
            emitToast("Removed item from Cart")
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            val saved = repository.toggleWishlist(productId)
            emitToast(if (saved) "Saved to Wishlist" else "Removed from Wishlist")
        }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        pincode: String,
        addressLine: String,
        cityState: String,
        paymentMethod: PaymentMethod
    ) {
        val items = cartLines.value
        if (items.isEmpty()) {
            emitToast("Your cart is empty")
            return
        }
        viewModelScope.launch {
            val orderId = repository.placeOrder(
                cartItems = items,
                customerName = customerName,
                phone = phone,
                pincode = pincode,
                addressLine = addressLine,
                cityState = cityState,
                paymentMethod = paymentMethod
            )
            emitToast("Order $orderId confirmed!")
            _screenStack.value = listOf(MvsScreen.Home, MvsScreen.OrderConfirmation(orderId))
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order.id, order.status)
            emitToast("Order ${order.id} status updated")
        }
    }

    fun saveProductFromAdmin(
        existingId: String?,
        title: String,
        category: ProductCategory,
        sellingPrice: Int,
        mrp: Int,
        inStock: Boolean,
        stockQuantity: Int,
        description: String,
        variantsCsv: String,
        imageUri: String,
        existingRating: Double = 4.5,
        existingReviewCount: Int = 120,
        existingCreatedAt: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val isNew = existingId == null
            val product = ProductEntity(
                id = existingId ?: "mvs-prod-${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                category = category.label,
                sellingPrice = sellingPrice.coerceAtLeast(1),
                mrp = mrp.coerceAtLeast(sellingPrice.coerceAtLeast(1)),
                discountPercent = 0,
                rating = existingRating,
                reviewCount = existingReviewCount,
                freeDelivery = true,
                verifiedMedical = true,
                inStock = inStock,
                stockQuantity = stockQuantity.coerceAtLeast(0),
                description = description.trim(),
                variantsCsv = variantsCsv.trim().ifBlank { "Standard Unit" },
                imageUri = imageUri.trim().ifBlank { "drawable:prod_multivitamin" },
                createdAt = existingCreatedAt
            )
            repository.upsertProduct(product)
            emitToast(
                if (isNew) "New product added to storefront!"
                else "Updated rate (${formatInr(product.sellingPrice)}) & details!"
            )
        }
    }

    fun deleteProductFromAdmin(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            emitToast("Deleted \"${product.title.take(28)}\"")
        }
    }

    suspend fun persistPickedImage(uri: Uri): String? {
        return repository.persistPickedImageToAppStorage(uri)
    }

    class Factory(private val repository: MvsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MvsViewModel(repository) as T
        }
    }
}
