package com.mandar.store.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mandar.store.R
import com.mandar.store.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(
    storeName: String,
    products: List<AdminProduct>,
    categories: List<String>,
    onAddItemClick: () -> Unit,
    onEditClick: (AdminProduct) -> Unit,
    onProfileClick: () -> Unit,
    onScanClick: () -> Unit,
    onReportsClick: () -> Unit,
    onStaffClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onEditCategoriesClick: () -> Unit,
    onMenuClick: () -> Unit,
    onSetupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedCategory by remember { mutableStateOf("All Inventory") }
    val displayCategories = remember(categories) { listOf("All Inventory") + categories }

    // Logic to filter and sort products based on category
    val filteredProducts = remember(products, selectedCategory) {
        val filtered = if (selectedCategory == "All Inventory") {
            products
        } else {
            products.filter { it.category.trim().equals(selectedCategory.trim(), ignoreCase = true) }
        }
        // Group by category, then sort by title
        filtered.sortedWith(compareBy({ it.category.lowercase() }, { it.title.lowercase() }))
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF3F4F6),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.padding(6.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            storeName,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profile")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventory") },
                    label = { Text("Inventory") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        indicatorColor = colorScheme.primary.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onReportsClick,
                    icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Reports") },
                    label = { Text("Reports") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onStaffClick,
                    icon = { Icon(Icons.Outlined.Badge, contentDescription = "Staff") },
                    label = { Text("Staff") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProfileClick,
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Search Bar
            OutlinedTextField(
                value = "",
                onValueChange = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search inventory, staff, or orders...", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                    focusedBorderColor = colorScheme.primary,
                    unfocusedContainerColor = Color(0xFFF3F4F6),
                    focusedContainerColor = Color(0xFFF3F4F6)
                ),
                singleLine = true
            )

            // Dashboard Summary Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2929))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("TOTAL PRODUCTS", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${products.size}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE5E7EB).copy(alpha = 0.5f))
                ) {
                    val lowStockCount = products.count { it.stock <= 5 }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("LOW STOCK", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$lowStockCount Items", color = Color(0xFFB91C1C), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Inventory Sections
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Inventory Sections",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onEditCategoriesClick, contentPadding = PaddingValues(0.dp)) {
                    Text("Edit Categories", color = Color(0xFFA67139), fontSize = 14.sp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                displayCategories.forEach { category ->
                    AdminCategoryChip(
                        text = category,
                        isSelected = selectedCategory == category,
                        onSelected = { selectedCategory = category }
                    )
                }
            }

            // Quick Actions
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(Icons.Default.AddBox, "ADD ITEM", Color(0xFFFFB366), onClick = onAddItemClick)
                QuickActionButton(Icons.Default.QrCodeScanner, "SCAN", Color(0xFF0F2929), onClick = onScanClick)
                QuickActionButton(Icons.Default.LocalShipping, "ORDERS", Color(0xFFE5E7EB), onClick = onOrdersClick)
                QuickActionButton(Icons.Default.Settings, "SETUP", Color(0xFFE5E7EB), onClick = onSetupClick)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Admin Product Grid
            filteredProducts.chunked(2).forEach { rowProducts ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    rowProducts.forEach { product ->
                        AdminProductCard(product, onEditClick = { onEditClick(product) }, modifier = Modifier.weight(1f))
                    }
                    if (rowProducts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdminCategoryChip(text: String, isSelected: Boolean, onSelected: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) colorScheme.primary else Color(0xFFE5E7EB).copy(alpha = 0.6f),
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clickable { onSelected() }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) Color.White else Color.DarkGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, bgColor: Color, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(12.dp),
            color = bgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon, 
                    contentDescription = label,
                    tint = if (bgColor == Color(0xFFE5E7EB)) Color.DarkGray else Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

@Composable
fun AdminProductCard(product: AdminProduct, onEditClick: () -> Unit, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    
    // Safety check for image resource ID
    val safeImageRes = remember(product.imageRes) {
        try {
            if (product.imageRes != 0) {
                context.resources.getResourceName(product.imageRes)
                product.imageRes
            } else {
                R.drawable.product
            }
        } catch (e: Exception) {
            R.drawable.product
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                if (product.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.product),
                        error = painterResource(R.drawable.product)
                    )
                } else {
                    Image(
                        painter = painterResource(id = safeImageRes),
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                
                // Stock Badge
                val isLowStock = product.stock <= 5
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isLowStock) Color(0xFFB91C1C) else Color(0xFF111827).copy(alpha = 0.8f),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        "STOCK: ${product.stock}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        product.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    if (product.quantity.isNotEmpty()) {
                        Text(
                            product.quantity,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA67139),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    product.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    minLines = 2,
                    color = colorScheme.onSurface,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        if (product.discountPrice.isNotEmpty() && product.actualPrice.isNotEmpty() && product.discountPrice != product.actualPrice) {
                            Text(
                                product.actualPrice,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray,
                                textDecoration = TextDecoration.LineThrough,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            product.price,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE5E7EB),
                        modifier = Modifier.size(32.dp),
                        onClick = onEditClick
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductScreenPreview() {
    StoreTheme {
        ProductScreen(
            storeName = "Store",
            products = emptyList(),
            categories = emptyList(),
            onAddItemClick = {},
            onEditClick = {},
            onProfileClick = {},
            onScanClick = {},
            onReportsClick = {},
            onStaffClick = {},
            onOrdersClick = {},
            onEditCategoriesClick = {},
            onMenuClick = {},
            onSetupClick = {}
        )
    }
}
