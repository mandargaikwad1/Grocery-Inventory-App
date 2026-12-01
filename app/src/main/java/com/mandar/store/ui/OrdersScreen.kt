package com.mandar.store.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    storeName: String,
    orders: List<Order>,
    onStatusUpdate: (Order, String) -> Unit,
    onInventoryClick: () -> Unit,
    onReportsClick: () -> Unit,
    onStaffClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("All") }
    val tabs = listOf("All", "Shipping", "Out for Delivery", "Delivered")
    var selectedOrderForDetails by remember { mutableStateOf<Order?>(null) }
    
    val filteredOrders = if (selectedTab == "All") orders else orders.filter { it.status == selectedTab }

    if (selectedOrderForDetails != null) {
        OrderDetailsDialog(
            order = selectedOrderForDetails!!,
            onDismiss = { selectedOrderForDetails = null }
        )
    }

    Scaffold(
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
                        Text(storeName, fontWeight = FontWeight.Bold)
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
                        Surface(shape = CircleShape, modifier = Modifier.size(32.dp), color = Color.LightGray) {
                            Icon(Icons.Default.Person, contentDescription = "Profile")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = false,
                    onClick = onInventoryClick,
                    icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventory") },
                    label = { Text("Inventory") }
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
                .background(Color(0xFFF9FAFB))
        ) {
            Text(
                "Orders",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF111827),
                            selectedLabelColor = Color.White
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredOrders) { order ->
                    OrderCard(
                        order = order, 
                        onStatusUpdate = onStatusUpdate,
                        onClick = { selectedOrderForDetails = order }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order, onStatusUpdate: (Order, String) -> Unit, onClick: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${order.date}, ${order.time}", color = Color.Gray, fontSize = 12.sp)
                }
                
                Box {
                    StatusBadge(order.status, onClick = { showMenu = true })
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        listOf("Shipping", "Out for Delivery", "Delivered").forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    onStatusUpdate(order, status)
                                    showMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color(0xFFE5E7EB), modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.padding(8.dp), tint = Color.Gray)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(order.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (order.phone.isNotEmpty()) {
                        Text("📞 ${order.phone}", color = Color.DarkGray, fontSize = 12.sp)
                    }
                    Text("${order.itemCount} items \u2022 ${order.shippingType}", color = Color.Gray, fontSize = 12.sp)
                    if (order.city.isNotEmpty()) {
                        Text("📍 Location: ${order.city}", color = Color(0xFFA67139), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFF3F4F6))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(order.total, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun OrderDetailsDialog(order: Order, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Order Details - ${order.orderNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                DetailItem("Customer", order.customerName)
                DetailItem("Phone", order.phone.ifEmpty { "Not provided" })
                
                val fullAddress = listOf(order.address, order.city, order.state, order.pincode)
                    .filter { it.isNotEmpty() }
                    .joinToString(", ")
                
                DetailItem("Shipping Address", fullAddress.ifEmpty { "No address provided" })
                DetailItem("Payment Method", order.paymentMethod)
                if (order.estimatedDelivery.isNotEmpty()) {
                    DetailItem("Est. Delivery", order.estimatedDelivery)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Text("Items Ordered:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                
                order.products?.forEach { product ->
                    val name = (product["name"] ?: product["title"] ?: product["productName"] ?: "Item").toString()
                    val qty = (product["quantity"] ?: product["qty"] ?: 1).toString()
                    val price = (product["price"] ?: "").toString()
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$name x$qty", modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Text(price, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    }
                }
                if (order.products.isNullOrEmpty()) {
                    Text("No item details available", color = Color.Gray, fontSize = 12.sp)
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 14.sp)
    }
}

@Composable
fun StatusBadge(status: String, onClick: () -> Unit) {
    val (bgColor, textColor) = when (status) {
        "Shipping" -> Color(0xFFFFEDD5) to Color(0xFF9A3412)
        "Out for Delivery" -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
        "Delivered" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        else -> Color(0xFFF3F4F6) to Color(0xFF374151)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
