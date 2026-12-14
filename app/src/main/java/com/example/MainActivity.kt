package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MvsDatabase
import com.example.data.model.MvsScreen
import com.example.data.repository.MvsRepository
import com.example.ui.MvsViewModel
import com.example.ui.components.StoreStickyHeader
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.MvsHealthcareTheme
import com.example.ui.util.WhatsAppShareHelper
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = MvsDatabase.getInstance(applicationContext)
        val repository = MvsRepository(
            context = applicationContext,
            productDao = database.productDao(),
            cartDao = database.cartDao(),
            wishlistDao = database.wishlistDao(),
            orderDao = database.orderDao()
        )

        setContent {
            MvsHealthcareTheme {
                val vm: MvsViewModel = viewModel(factory = MvsViewModel.Factory(repository))
                MvsHealthcareApp(viewModel = vm)
            }
        }
    }
}

private data class TopLevelTab(
    val screen: MvsScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun MvsHealthcareApp(viewModel: MvsViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val cartLines by viewModel.cartLines.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val wishlistProducts by viewModel.wishlistProducts.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val adminMetrics by viewModel.adminMetrics.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.updateSearchQuery(spoken)
                viewModel.switchTopLevel(MvsScreen.Home)
                viewModel.emitToast("Searching for \"$spoken\"")
            }
        }
    }

    val visualSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateSearchQuery("Monitor")
            viewModel.switchTopLevel(MvsScreen.Home)
            viewModel.emitToast("Visual match: showing diagnostic devices")
        }
    }

    val topTabs = remember {
        listOf(
            TopLevelTab(
                screen = MvsScreen.Home,
                label = "Shop",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_shop"
            ),
            TopLevelTab(
                screen = MvsScreen.Wishlist,
                label = "Wishlist",
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                testTag = "nav_wishlist"
            ),
            TopLevelTab(
                screen = MvsScreen.Orders,
                label = "Orders",
                selectedIcon = Icons.Filled.LocalShipping,
                unselectedIcon = Icons.Outlined.LocalShipping,
                testTag = "nav_orders"
            ),
            TopLevelTab(
                screen = MvsScreen.AdminDashboard,
                label = "Seller",
                selectedIcon = Icons.Filled.AdminPanelSettings,
                unselectedIcon = Icons.Outlined.AdminPanelSettings,
                testTag = "nav_seller"
            )
        )
    }

    val isTopLevelScreen = currentScreen == MvsScreen.Home ||
        currentScreen == MvsScreen.Wishlist ||
        currentScreen == MvsScreen.Orders ||
        currentScreen == MvsScreen.AdminDashboard

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (isTopLevelScreen) {
                    StoreStickyHeader(
                        searchQuery = filterState.searchQuery,
                        onSearchQueryChange = {
                            viewModel.updateSearchQuery(it)
                            if (currentScreen != MvsScreen.Home && it.isNotEmpty()) {
                                viewModel.switchTopLevel(MvsScreen.Home)
                            }
                        },
                        onVoiceSearchClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak product name...")
                            }
                            if (intent.resolveActivity(context.packageManager) != null) {
                                voiceSearchLauncher.launch(intent)
                            } else {
                                viewModel.emitToast("Voice input unavailable on this emulator; type in search bar")
                            }
                        },
                        onCameraSearchClick = {
                            visualSearchLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        wishlistCount = wishlistIds.size,
                        cartCount = cartCount,
                        isAdminActive = currentScreen == MvsScreen.AdminDashboard,
                        onLogoClick = { viewModel.switchTopLevel(MvsScreen.Home) },
                        onAdminClick = {
                            if (currentScreen == MvsScreen.AdminDashboard) {
                                viewModel.switchTopLevel(MvsScreen.Home)
                            } else {
                                viewModel.switchTopLevel(MvsScreen.AdminDashboard)
                            }
                        },
                        onWishlistClick = { viewModel.switchTopLevel(MvsScreen.Wishlist) },
                        onCartClick = { viewModel.navigateTo(MvsScreen.Cart) },
                        showSearchBar = currentScreen == MvsScreen.Home
                    )
                }
            },
            bottomBar = {
                if (isTopLevelScreen && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.switchTopLevel(tab.screen) },
                                icon = {
                                    val badgeCount = when (tab.screen) {
                                        MvsScreen.Wishlist -> wishlistIds.size
                                        MvsScreen.Orders -> orders.size
                                        else -> 0
                                    }
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                    Text(badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelScreen && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.switchTopLevel(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = currentScreen,
                        label = "mvs_screen_transition"
                    ) { screen ->
                        when (screen) {
                            MvsScreen.Home -> {
                                HomeScreen(
                                    products = filteredProducts,
                                    wishlistIds = wishlistIds,
                                    filterState = filterState,
                                    onCategorySelected = viewModel::selectCategory,
                                    onSortSelected = viewModel::updateSort,
                                    onPriceFilterSelected = viewModel::updatePriceFilter,
                                    onRatingFilterSelected = viewModel::updateRatingFilter,
                                    onDiscountFilterSelected = viewModel::updateDiscountFilter,
                                    onClearFilters = viewModel::clearAllFilters,
                                    onProductClick = { product ->
                                        viewModel.navigateTo(MvsScreen.ProductDetail(product.id))
                                    },
                                    onToggleWishlist = { product ->
                                        viewModel.toggleWishlist(product.id)
                                    },
                                    onShareWhatsApp = { product ->
                                        val msg = WhatsAppShareHelper.shareProductOnWhatsApp(
                                            context = context,
                                            product = product,
                                            resellerMarginInr = 0
                                        )
                                        viewModel.emitToast(msg)
                                    }
                                )
                            }

                            is MvsScreen.ProductDetail -> {
                                val product by viewModel.observeProduct(screen.productId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                val current = product ?: allProducts.firstOrNull { it.id == screen.productId }
                                if (current != null) {
                                    ProductDetailScreen(
                                        product = current,
                                        isWishlisted = current.id in wishlistIds,
                                        onBack = viewModel::navigateBack,
                                        onToggleWishlist = { viewModel.toggleWishlist(current.id) },
                                        onAddToCart = { variant ->
                                            viewModel.addToCart(current, variant, openCartAfter = false)
                                        },
                                        onBuyNow = { variant ->
                                            viewModel.addToCart(current, variant, openCartAfter = true)
                                        },
                                        onShareWhatsAppWithMargin = { margin ->
                                            val msg = WhatsAppShareHelper.shareProductOnWhatsApp(
                                                context = context,
                                                product = current,
                                                resellerMarginInr = margin
                                            )
                                            viewModel.emitToast(msg)
                                        }
                                    )
                                }
                            }

                            MvsScreen.Cart -> {
                                CartScreen(
                                    cartLines = cartLines,
                                    onBack = viewModel::navigateBack,
                                    onUpdateQuantity = viewModel::updateCartQuantity,
                                    onRemoveItem = viewModel::removeFromCart,
                                    onProceedToCheckout = { viewModel.navigateTo(MvsScreen.Checkout) },
                                    onExploreProducts = { viewModel.switchTopLevel(MvsScreen.Home) }
                                )
                            }

                            MvsScreen.Checkout -> {
                                CheckoutScreen(
                                    cartLines = cartLines,
                                    onBack = viewModel::navigateBack,
                                    onPlaceOrder = viewModel::placeOrder
                                )
                            }

                            is MvsScreen.OrderConfirmation -> {
                                val order by viewModel.observeOrder(screen.orderId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                OrderConfirmationScreen(
                                    order = order,
                                    orderId = screen.orderId,
                                    onTrackOrders = { viewModel.switchTopLevel(MvsScreen.Orders) },
                                    onContinueShopping = { viewModel.switchTopLevel(MvsScreen.Home) }
                                )
                            }

                            MvsScreen.Wishlist -> {
                                WishlistScreen(
                                    products = wishlistProducts,
                                    onBack = { viewModel.switchTopLevel(MvsScreen.Home) },
                                    onProductClick = { product ->
                                        viewModel.navigateTo(MvsScreen.ProductDetail(product.id))
                                    },
                                    onRemoveWishlist = { product ->
                                        viewModel.toggleWishlist(product.id)
                                    },
                                    onMoveToCart = { product ->
                                        val firstVariant = product.variantsCsv
                                            .split("|")
                                            .firstOrNull { it.isNotBlank() }
                                            ?.trim() ?: "Standard Unit"
                                        viewModel.addToCart(product, firstVariant, openCartAfter = false)
                                    },
                                    onShareWhatsApp = { product ->
                                        val msg = WhatsAppShareHelper.shareProductOnWhatsApp(
                                            context = context,
                                            product = product,
                                            resellerMarginInr = 0
                                        )
                                        viewModel.emitToast(msg)
                                    },
                                    onBrowseStore = { viewModel.switchTopLevel(MvsScreen.Home) }
                                )
                            }

                            MvsScreen.Orders -> {
                                OrdersScreen(
                                    orders = orders,
                                    onBack = { viewModel.switchTopLevel(MvsScreen.Home) },
                                    onBrowseStore = { viewModel.switchTopLevel(MvsScreen.Home) }
                                )
                            }

                            MvsScreen.AdminDashboard -> {
                                AdminDashboardScreen(
                                    metrics = adminMetrics,
                                    products = allProducts,
                                    orders = orders,
                                    onBack = { viewModel.switchTopLevel(MvsScreen.Home) },
                                    onSaveProduct = viewModel::saveProductFromAdmin,
                                    onDeleteProduct = viewModel::deleteProductFromAdmin,
                                    onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                    onPersistPickedImage = viewModel::persistPickedImage,
                                    onEmitToast = viewModel::emitToast
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
