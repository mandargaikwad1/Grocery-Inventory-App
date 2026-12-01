package com.mandar.store.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mandar.store.R
import com.mandar.store.ui.theme.StoreTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    products: List<AdminProduct>,
    onInventoryClick: () -> Unit,
    onStaffClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    // REAL-TIME ANALYTICS CALCULATIONS
    val totalSoldUnits = products.sumOf { it.soldCount }
    val totalRevenue = products.sumOf { product ->
        val priceVal = product.price.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0
        priceVal * product.soldCount
    }
    
    // Calculate total value of items currently in stock
    val totalInventoryValue = products.sumOf { product ->
        val priceVal = product.price.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0
        priceVal * product.stock
    }

    // Inventory Health Metrics
    val lowStockCount = products.count { it.stock in 1..5 }
    val outOfStockCount = products.count { it.stock == 0 }

    // Revenue by Category Distribution
    val categoryRevenue = products.groupBy { it.category }
        .mapValues { entry -> 
            entry.value.sumOf { p -> 
                (p.price.replace("$", "").replace(",", "").toDoubleOrNull() ?: 0.0) * p.soldCount 
            }
        }
        .toList()
        .sortedByDescending { it.second }
    
    // FIX: Ensure maxCategoryRevenue is at least 1.0 to avoid NaN division
    val maxCategoryRevenue = categoryRevenue.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1.0

    // Top Selling Products based on soldCount
    val topProducts = products.sortedByDescending { it.soldCount }.take(3)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Reports Analysis", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Outlined.Notifications, "Notifications") }
                    Surface(
                        modifier = Modifier.padding(end = 16.dp).size(32.dp).clip(CircleShape).background(Color(0xFFE5E7EB)),
                        onClick = onProfileClick
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("AD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(
                    selected = false,
                    onClick = onInventoryClick,
                    icon = { Icon(Icons.Outlined.Inventory, "Inventory") },
                    label = { Text("Inventory") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.BarChart, "Reports") },
                    label = { Text("Reports") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = colorScheme.primary, indicatorColor = colorScheme.primary.copy(alpha = 0.1f))
                )
                NavigationBarItem(selected = false, onClick = onStaffClick, icon = { Icon(Icons.Outlined.Badge, "Staff") }, label = { Text("Staff") })
                NavigationBarItem(selected = false, onClick = onProfileClick, icon = { Icon(Icons.Outlined.Person, "Profile") }, label = { Text("Profile") })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF9FAFB)).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Summary Cards
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCardSmall(Modifier.weight(1f), "Live Revenue", String.format(Locale.US, "$%,.0f", totalRevenue), "+12%", true)
                StatCardSmall(Modifier.weight(1f), "Asset Value", String.format(Locale.US, "$%,.0f", totalInventoryValue), "Stock", false)
            }

            // Inventory Health Card
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Inventory Health", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("$lowStockCount Low Stock / $outOfStockCount Empty", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    if (outOfStockCount > 0) {
                        Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(8.dp)) {
                            Text("Action Required", modifier = Modifier.padding(8.dp), color = Color(0xFFB91C1C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Sales Trend Chart
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Growth Trajectory", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    SalesTrendChart(modifier = Modifier.height(150.dp).fillMaxWidth())
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach {
                            Text(it, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Revenue Distribution by Category
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Revenue Contribution", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    if (categoryRevenue.isEmpty()) {
                        Text("No sales data recorded.", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        categoryRevenue.take(4).forEach { (category, revenue) ->
                            val progress = (revenue / maxCategoryRevenue).toFloat()
                            CategoryProgress(
                                label = category, 
                                progress = progress, 
                                percentage = String.format(Locale.US, "$%,.0f", revenue)
                            )
                        }
                    }
                }
            }

            // Top Performing Products
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Best Sellers", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (topProducts.isEmpty()) {
                        Text("No items sold yet.", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        topProducts.forEach { product ->
                            TopProductItemRow(product)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StatCardSmall(modifier: Modifier = Modifier, label: String, value: String, subLabel: String, isGood: Boolean) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black)
                Surface(
                    color = if (isGood) Color(0xFFE6F4EA) else Color(0xFFF3F4F6),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        subLabel, 
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        color = if (isGood) Color(0xFF1E8E3E) else Color.DarkGray,
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SalesTrendChart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val points = listOf(0.75f, 0.72f, 0.74f, 0.65f, 0.55f, 0.48f, 0.45f) // Dummy visual trend
        
        val path = Path().apply {
            moveTo(0f, height * points[0])
            for (i in 1 until points.size) {
                val x = (width / (points.size - 1)) * i
                val y = height * points[i]
                val prevX = (width / (points.size - 1)) * (i - 1)
                val prevY = height * points[i - 1]
                cubicTo((prevX + x) / 2, prevY, (prevX + x) / 2, y, x, y)
            }
        }
        drawPath(path = path, color = Color(0xFF0F2929), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(color = Color(0xFF0F2929), radius = 4.dp.toPx(), center = Offset(width, height * points.last()))
    }
}

@Composable
fun CategoryProgress(label: String, progress: Float, percentage: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(percentage, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        // Ensure progress is a valid float number and within 0..1
        val safeProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { safeProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF0F2929),
            trackColor = Color(0xFFF3F4F6),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun TopProductItemRow(product: AdminProduct) {
    val context = LocalContext.current
    val safeImageRes = remember(product.imageRes) {
        try {
            if (product.imageRes != 0) {
                context.resources.getResourceName(product.imageRes)
                product.imageRes
            } else R.drawable.product
        } catch (e: Exception) { R.drawable.product }
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = safeImageRes),
                contentDescription = null,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                Text("Stock: ${product.stock}", color = Color.Gray, fontSize = 11.sp)
            }
            Text("${product.soldCount} sold", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F2929))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
    StoreTheme {
        ReportsScreen(products = emptyList(), onInventoryClick = {}, onStaffClick = {}, onProfileClick = {})
    }
}
