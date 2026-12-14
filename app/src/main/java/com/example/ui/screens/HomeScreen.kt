package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.model.DiscountFilter
import com.example.data.model.PriceFilter
import com.example.data.model.ProductCategory
import com.example.data.model.RatingFilter
import com.example.data.model.SortOption
import com.example.ui.FilterState
import com.example.ui.components.ProductCard
import com.example.ui.theme.MedicalTeal
import com.example.ui.theme.TrustGreen
import kotlinx.coroutines.delay

private data class HeroBannerData(
    val title: String,
    val subtitle: String,
    val badge: String,
    val drawableRes: Int,
    val targetCategory: ProductCategory
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    products: List<ProductEntity>,
    wishlistIds: Set<String>,
    filterState: FilterState,
    onCategorySelected: (ProductCategory) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onPriceFilterSelected: (PriceFilter) -> Unit,
    onRatingFilterSelected: (RatingFilter) -> Unit,
    onDiscountFilterSelected: (DiscountFilter) -> Unit,
    onClearFilters: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onShareWhatsApp: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val banners = remember {
        listOf(
            HeroBannerData(
                title = "Wholesale Prices on\nHealthcare Essentials",
                subtitle = "Direct clinic & reseller rates • Up to 58% Off",
                badge = "MVS WHOLESALE",
                drawableRes = R.drawable.img_banner_wholesale,
                targetCategory = ProductCategory.ALL
            ),
            HeroBannerData(
                title = "Verified Diagnostic\nDevices & Kits",
                subtitle = "BP Monitors, Oximeters & Glucometers",
                badge = "CLINICAL GRADE",
                drawableRes = R.drawable.img_banner_diagnostics,
                targetCategory = ProductCategory.DIAGNOSTIC_DEVICES
            ),
            HeroBannerData(
                title = "Pure Ayurveda &\nDaily Immunity",
                subtitle = "AYUSH certified herbs & multivitamins",
                badge = "WELLNESS DEALS",
                drawableRes = R.drawable.img_banner_ayurveda,
                targetCategory = ProductCategory.AYURVEDA
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4500)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    val activeFiltersCount = listOf(
        filterState.priceFilter != PriceFilter.ALL,
        filterState.ratingFilter != RatingFilter.ALL,
        filterState.discountFilter != DiscountFilter.ALL,
        filterState.category != ProductCategory.ALL
    ).count { it }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 166.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Category Circles Strip
        item(span = { GridItemSpan(maxLineSpan) }) {
            CategoryCirclesRow(
                selectedCategory = filterState.category,
                onSelect = onCategorySelected
            )
        }

        // Promotional Hero Carousel
        if (filterState.searchQuery.isBlank() && filterState.category == ProductCategory.ALL) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) { page ->
                        val banner = banners[page]
                        HeroBannerCard(
                            banner = banner,
                            onClick = { onCategorySelected(banner.targetCategory) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(banners.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (selected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                }
            }

            // Trust Highlights Strip
            item(span = { GridItemSpan(maxLineSpan) }) {
                TrustHighlightsStrip()
            }
        }

        // Filter & Sort Bar
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Box {
                            FilterChip(
                                selected = filterState.sortOption != SortOption.RELEVANCE,
                                onClick = { showSortMenu = true },
                                label = {
                                    Text(
                                        text = if (filterState.sortOption == SortOption.RELEVANCE) {
                                            "Sort"
                                        } else {
                                            filterState.sortOption.label
                                        },
                                        maxLines = 1
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("sort_chip")
                            )

                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        trailingIcon = {
                                            if (filterState.sortOption == option) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSortSelected(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        FilterChip(
                            selected = activeFiltersCount > 0,
                            onClick = { showFilterSheet = true },
                            label = {
                                Text(
                                    if (activeFiltersCount > 0) "Filters ($activeFiltersCount)" else "Filters"
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_sheet_chip")
                        )
                    }

                    item {
                        FilterChip(
                            selected = filterState.priceFilter == PriceFilter.UNDER_500,
                            onClick = {
                                onPriceFilterSelected(
                                    if (filterState.priceFilter == PriceFilter.UNDER_500) PriceFilter.ALL
                                    else PriceFilter.UNDER_500
                                )
                            },
                            label = { Text("Under ₹500") }
                        )
                    }

                    item {
                        FilterChip(
                            selected = filterState.ratingFilter == RatingFilter.FOUR_FIVE_PLUS,
                            onClick = {
                                onRatingFilterSelected(
                                    if (filterState.ratingFilter == RatingFilter.FOUR_FIVE_PLUS) RatingFilter.ALL
                                    else RatingFilter.FOUR_FIVE_PLUS
                                )
                            },
                            label = { Text("4.5★+") }
                        )
                    }

                    item {
                        FilterChip(
                            selected = filterState.discountFilter == DiscountFilter.FIFTY_PLUS,
                            onClick = {
                                onDiscountFilterSelected(
                                    if (filterState.discountFilter == DiscountFilter.FIFTY_PLUS) DiscountFilter.ALL
                                    else DiscountFilter.FIFTY_PLUS
                                )
                            },
                            label = { Text("50%+ Off") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${products.size} Healthcare Products",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (activeFiltersCount > 0 || filterState.searchQuery.isNotBlank() || filterState.sortOption != SortOption.RELEVANCE) {
                        TextButton(onClick = onClearFilters) {
                            Text("Reset All")
                        }
                    }
                }
            }
        }

        if (products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyFilterState(onReset = onClearFilters)
            }
        } else {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isWishlisted = product.id in wishlistIds,
                    onProductClick = { onProductClick(product) },
                    onToggleWishlist = { onToggleWishlist(product) },
                    onShareWhatsApp = { onShareWhatsApp(product) }
                )
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Healthcare Products",
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = {
                        onClearFilters()
                        showFilterSheet = false
                    }) {
                        Text("Clear All")
                    }
                }

                FilterSectionGroup(
                    title = "Category",
                    items = ProductCategory.entries,
                    selected = filterState.category,
                    labelOf = { it.label },
                    onSelect = onCategorySelected
                )

                FilterSectionGroup(
                    title = "Price Range",
                    items = PriceFilter.entries,
                    selected = filterState.priceFilter,
                    labelOf = { it.label },
                    onSelect = onPriceFilterSelected
                )

                FilterSectionGroup(
                    title = "Customer Rating",
                    items = RatingFilter.entries,
                    selected = filterState.ratingFilter,
                    labelOf = { it.label },
                    onSelect = onRatingFilterSelected
                )

                FilterSectionGroup(
                    title = "Discount",
                    items = DiscountFilter.entries,
                    selected = filterState.discountFilter,
                    labelOf = { it.label },
                    onSelect = onDiscountFilterSelected
                )

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Show ${products.size} Products")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CategoryCirclesRow(
    selectedCategory: ProductCategory,
    onSelect: (ProductCategory) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(ProductCategory.entries) { category ->
            val selected = category == selectedCategory
            val icon = categoryIcon(category)
            val tint = categoryTint(category)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelect(category) }
                    .padding(vertical = 4.dp)
                    .testTag("category_circle_${category.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else tint.copy(alpha = 0.13f)
                        )
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else tint.copy(alpha = 0.35f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.label,
                        tint = if (selected) Color.White else tint,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = category.shortLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    banner: HeroBannerData,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onClick() }
    ) {
        Image(
            painter = painterResource(id = banner.drawableRes),
            contentDescription = banner.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.62f),
                            Color.Black.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .fillMaxWidth(0.64f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = banner.badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = banner.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 23.sp
                )
            )
            Text(
                text = banner.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White.copy(alpha = 0.92f)
                )
            )
        }
    }
}

@Composable
private fun TrustHighlightsStrip() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustBadgeItem(
                icon = Icons.Rounded.VerifiedUser,
                label = "Verified Medical",
                tint = MedicalTeal
            )
            TrustBadgeItem(
                icon = Icons.Rounded.LocalShipping,
                label = "Free Delivery",
                tint = TrustGreen
            )
            TrustBadgeItem(
                icon = Icons.Rounded.MedicalServices,
                label = "Wholesale Rates",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TrustBadgeItem(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun <T> FilterSectionGroup(
    title: String,
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { item ->
                FilterChip(
                    selected = item == selected,
                    onClick = { onSelect(item) },
                    label = { Text(labelOf(item)) }
                )
            }
        }
    }
}

@Composable
private fun EmptyFilterState(onReset: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "No matching healthcare items",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Try clearing filters or searching another medical keyword.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                textAlign = TextAlign.Center
            )
            OutlinedButton(onClick = onReset) {
                Text("Reset Filters")
            }
        }
    }
}

private fun categoryIcon(category: ProductCategory): ImageVector = when (category) {
    ProductCategory.ALL -> Icons.Rounded.GridView
    ProductCategory.MEDICINES -> Icons.Rounded.Medication
    ProductCategory.DIAGNOSTIC_DEVICES -> Icons.Rounded.MonitorHeart
    ProductCategory.SURGICAL -> Icons.Rounded.MedicalServices
    ProductCategory.AYURVEDA -> Icons.Rounded.Spa
    ProductCategory.FITNESS -> Icons.Rounded.FitnessCenter
    ProductCategory.BABY_CARE -> Icons.Rounded.BabyChangingStation
}

private fun categoryTint(category: ProductCategory): Color = when (category) {
    ProductCategory.ALL -> Color(0xFF9F2089)
    ProductCategory.MEDICINES -> Color(0xFFDC2626)
    ProductCategory.DIAGNOSTIC_DEVICES -> Color(0xFF0D9488)
    ProductCategory.SURGICAL -> Color(0xFF2563EB)
    ProductCategory.AYURVEDA -> Color(0xFF15803D)
    ProductCategory.FITNESS -> Color(0xFFD97706)
    ProductCategory.BABY_CARE -> Color(0xFFEC4899)
}
