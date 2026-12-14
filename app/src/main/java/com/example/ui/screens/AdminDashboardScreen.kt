package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.model.AdminMetrics
import com.example.data.model.OrderStatus
import com.example.data.model.ProductCategory
import com.example.ui.components.ProductImage
import com.example.ui.theme.MedicalTeal
import com.example.ui.theme.TrustAmber
import com.example.ui.theme.TrustAmberBg
import com.example.ui.theme.TrustGreen
import com.example.ui.theme.TrustGreenBg
import com.example.ui.util.formatInr
import com.example.ui.util.formatOrderDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    metrics: AdminMetrics,
    products: List<ProductEntity>,
    orders: List<OrderEntity>,
    onBack: () -> Unit,
    onSaveProduct: (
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
        existingRating: Double,
        existingReviewCount: Int,
        existingCreatedAt: Long
    ) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onAdvanceOrderStatus: (OrderEntity) -> Unit,
    onPersistPickedImage: suspend (Uri) -> String?,
    onEmitToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var deleteConfirmProduct by remember { mutableStateOf<ProductEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Seller Header + Add Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Seller Dashboard",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Live rate, inventory & image editor",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    Button(
                        onClick = {
                            editingProduct = null
                            isCreatingNew = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("admin_add_product_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Product", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Summary Metrics KPI Dashboard (2x2 Grid)
            item {
                AdminMetricsGrid(metrics = metrics, totalCatalogCount = products.size)
            }

            // Inventory / Orders Switch Tabs
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Inventory (${products.size})") },
                            modifier = Modifier.testTag("admin_tab_inventory")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Orders (${orders.size})") },
                            modifier = Modifier.testTag("admin_tab_orders")
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                items(products, key = { it.id }) { product ->
                    AdminProductRowCard(
                        product = product,
                        onEditClick = {
                            editingProduct = product
                            isCreatingNew = false
                        },
                        onDeleteClick = { deleteConfirmProduct = product }
                    )
                }
            } else {
                if (orders.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "No customer orders yet",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Orders placed from the storefront will appear here so you can update delivery status.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        AdminOrderCard(
                            order = order,
                            onAdvanceStatus = { onAdvanceOrderStatus(order) }
                        )
                    }
                }
            }
        }
    }

    if (isCreatingNew || editingProduct != null) {
        ProductEditorSheet(
            initialProduct = editingProduct,
            onDismiss = {
                isCreatingNew = false
                editingProduct = null
            },
            onSave = { title, category, price, mrp, inStock, stockQty, desc, variants, imageUri ->
                val existing = editingProduct
                onSaveProduct(
                    existing?.id,
                    title,
                    category,
                    price,
                    mrp,
                    inStock,
                    stockQty,
                    desc,
                    variants,
                    imageUri,
                    existing?.rating ?: 4.5,
                    existing?.reviewCount ?: 120,
                    existing?.createdAt ?: System.currentTimeMillis()
                )
                isCreatingNew = false
                editingProduct = null
            },
            onPersistPickedImage = onPersistPickedImage,
            onEmitToast = onEmitToast
        )
    }

    deleteConfirmProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmProduct = null },
            title = { Text("Delete Product?") },
            text = {
                Text("Remove \"${target.title}\" from your MVS Healthcare catalog? This also removes it from carts & wishlists.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        deleteConfirmProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmProduct = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminMetricsGrid(
    metrics: AdminMetrics,
    totalCatalogCount: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricKpiCard(
                title = "Total Revenue",
                value = formatInr(metrics.totalRevenueInr),
                subtitle = "INR from placed orders",
                icon = Icons.Rounded.CurrencyRupee,
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                title = "Orders Placed",
                value = metrics.totalOrdersPlaced.toString(),
                subtitle = "Lifetime storefront orders",
                icon = Icons.Rounded.ShoppingBag,
                accentColor = MedicalTeal,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricKpiCard(
                title = "Active Products",
                value = "${metrics.activeProductsCount} / $totalCatalogCount",
                subtitle = "In-stock SKUs live",
                icon = Icons.Rounded.Inventory2,
                accentColor = TrustGreen,
                containerColor = TrustGreenBg,
                modifier = Modifier.weight(1f)
            )
            MetricKpiCard(
                title = "Pending Deliveries",
                value = metrics.pendingDeliveries.toString(),
                subtitle = "Awaiting delivery",
                icon = Icons.Rounded.PendingActions,
                accentColor = TrustAmber,
                containerColor = TrustAmberBg,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminProductRowCard(
    product: ProductEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                imageUri = product.imageUri,
                contentDescription = product.title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatInr(product.sellingPrice),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = formatInr(product.mrp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    if (product.discountPercent > 0) {
                        Text(
                            text = "${product.discountPercent}% off",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TrustGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = product.category,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = if (product.inStock) TrustGreenBg else MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (product.inStock) "In Stock (${product.stockQuantity})" else "Out of Stock",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (product.inStock) TrustGreen else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("admin_edit_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("admin_delete_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderEntity,
    onAdvanceStatus: () -> Unit
) {
    val status = OrderStatus.fromLabel(order.status)
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.id} • ${order.customerName}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${formatOrderDate(order.createdAt)} • ${order.paymentMethod}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Text(
                    text = formatInr(order.orderTotal),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (status == OrderStatus.DELIVERED) TrustGreenBg else TrustAmberBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Status: ${status.label}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (status == OrderStatus.DELIVERED) TrustGreen else TrustAmber
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (status != OrderStatus.DELIVERED) {
                    Button(
                        onClick = onAdvanceStatus,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Mark ${status.next().label}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
    initialProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: ProductCategory,
        sellingPrice: Int,
        mrp: Int,
        inStock: Boolean,
        stockQuantity: Int,
        description: String,
        variantsCsv: String,
        imageUri: String
    ) -> Unit,
    onPersistPickedImage: suspend (Uri) -> String?,
    onEmitToast: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    var title by remember(initialProduct) { mutableStateOf(initialProduct?.title.orEmpty()) }
    var selectedCategory by remember(initialProduct) {
        mutableStateOf(
            initialProduct?.let { ProductCategory.fromLabel(it.category) }
                ?: ProductCategory.DIAGNOSTIC_DEVICES
        )
    }
    var sellingPriceText by remember(initialProduct) {
        mutableStateOf(initialProduct?.sellingPrice?.toString() ?: "")
    }
    var mrpText by remember(initialProduct) {
        mutableStateOf(initialProduct?.mrp?.toString() ?: "")
    }
    var inStock by remember(initialProduct) { mutableStateOf(initialProduct?.inStock ?: true) }
    var stockQtyText by remember(initialProduct) {
        mutableStateOf(initialProduct?.stockQuantity?.toString() ?: "50")
    }
    var variantsCsv by remember(initialProduct) {
        mutableStateOf(initialProduct?.variantsCsv ?: "Standard Unit|Pack of 2")
    }
    var description by remember(initialProduct) {
        mutableStateOf(initialProduct?.description.orEmpty())
    }
    var imageUri by remember(initialProduct) {
        mutableStateOf(initialProduct?.imageUri ?: "drawable:prod_multivitamin")
    }
    var urlFieldText by remember(initialProduct) {
        mutableStateOf(
            if (initialProduct?.imageUri?.startsWith("http") == true) initialProduct.imageUri else ""
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val sellingPriceInt = sellingPriceText.toIntOrNull() ?: 0
    val mrpInt = mrpText.toIntOrNull() ?: 0
    val liveDiscount = if (mrpInt > sellingPriceInt && mrpInt > 0 && sellingPriceInt > 0) {
        (((mrpInt - sellingPriceInt) * 100.0) / mrpInt).toInt().coerceIn(0, 99)
    } else {
        0
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val persisted = onPersistPickedImage(uri)
                if (persisted != null) {
                    imageUri = persisted
                    onEmitToast("Image uploaded & preview updated!")
                } else {
                    onEmitToast("Could not read selected image")
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initialProduct == null) "Add Healthcare Product" else "Edit Product Rate & Image",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )

            if (validationError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            // Live Image Preview + Upload / URL Editor
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProductImage(
                            imageUri = imageUri,
                            contentDescription = "Live product preview",
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Product Image Preview",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .testTag("admin_upload_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload Photo", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = urlFieldText,
                            onValueChange = { urlFieldText = it },
                            label = { Text("Or Paste Image URL (https://...)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_image_url_input")
                        )
                        OutlinedButton(
                            onClick = {
                                val trimmed = urlFieldText.trim()
                                if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                                    imageUri = trimmed
                                    onEmitToast("Image URL preview applied")
                                } else {
                                    onEmitToast("Enter a valid http:// or https:// image URL")
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("admin_apply_url_button")
                        ) {
                            Text("Apply")
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Product Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_title_input")
            )

            // Selling Price & MRP with Auto-calculated % Discount
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = sellingPriceText,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) sellingPriceText = it },
                    label = { Text("Selling Price (₹)") },
                    prefix = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_price_input")
                )
                OutlinedTextField(
                    value = mrpText,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) mrpText = it },
                    label = { Text("Original MRP (₹)") },
                    prefix = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_mrp_input")
                )
            }

            Surface(
                color = if (liveDiscount > 0) TrustGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (liveDiscount > 0) {
                        "Auto-Calculated Discount: $liveDiscount% OFF (Customer saves ${formatInr(mrpInt - sellingPriceInt)})"
                    } else {
                        "Tip: Set Original MRP higher than Selling Price to display a % discount badge"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (liveDiscount > 0) TrustGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            // Category Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProductCategory.productCategories.forEach { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.shortLabel) }
                        )
                    }
                }
            }

            // Stock Toggle & Quantity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { inStock = !inStock }
                        .padding(vertical = 4.dp)
                ) {
                    Switch(
                        checked = inStock,
                        onCheckedChange = { inStock = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (inStock) "In Stock" else "Out of Stock",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                OutlinedTextField(
                    value = stockQtyText,
                    onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) stockQtyText = it },
                    label = { Text("Stock Qty") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedTextField(
                value = variantsCsv,
                onValueChange = { variantsCsv = it },
                label = { Text("Pack Variants (separated by |)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Product Description") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_description_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val price = sellingPriceText.toIntOrNull()
                        val mrp = mrpText.toIntOrNull() ?: price
                        when {
                            title.isBlank() -> validationError = "Product title is required"
                            price == null || price <= 0 -> validationError = "Enter a valid selling price in ₹"
                            mrp == null || mrp < price -> validationError = "MRP must be greater than or equal to Selling Price"
                            description.isBlank() -> validationError = "Product description is required"
                            else -> {
                                validationError = null
                                onSave(
                                    title,
                                    selectedCategory,
                                    price,
                                    mrp,
                                    inStock,
                                    stockQtyText.toIntOrNull() ?: 50,
                                    description,
                                    variantsCsv,
                                    imageUri
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("admin_save_product_button")
                ) {
                    Text(
                        text = if (initialProduct == null) "Publish Product" else "Save Changes",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
