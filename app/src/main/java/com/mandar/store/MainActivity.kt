package com.mandar.store

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage
import com.mandar.store.ui.*
import com.mandar.store.ui.theme.StoreTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val CHANNEL_ID = "orders_channel"
    private var isInitialLoad = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel()
        
        val database = FirebaseDatabase.getInstance().getReference("products")
        val ordersDatabase = FirebaseDatabase.getInstance().getReference("orders")
        val categoriesDatabase = FirebaseDatabase.getInstance().getReference("categories")
        val settingsDatabase = FirebaseDatabase.getInstance().getReference("settings")
        val storage = FirebaseStorage.getInstance("gs://store-8721e.firebasestorage.app").reference.child("product_images")
        
        setContent {
            val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
            var isDarkMode by rememberSaveable { mutableStateOf(systemDark) }

            StoreTheme(darkTheme = isDarkMode) {
                val auth = FirebaseAuth.getInstance()
                val context = LocalContext.current
                
                var currentUser by remember { mutableStateOf(auth.currentUser) }
                var currentScreen by rememberSaveable { mutableStateOf(if (auth.currentUser != null) "products" else "login") }
                var productToEditAdmin by remember { mutableStateOf<AdminProduct?>(null) }
                var productList by remember { mutableStateOf<List<AdminProduct>>(emptyList()) }
                var orderList by remember { mutableStateOf<List<Order>>(emptyList()) }
                var categoryList by remember { mutableStateOf<List<String>>(emptyList()) }
                var storeName by rememberSaveable { mutableStateOf("Store") }
                var showCategoryDialog by remember { mutableStateOf(false) }

                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (!isGranted) {
                        Toast.makeText(context, "Order notifications disabled.", Toast.LENGTH_SHORT).show()
                    }
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                        if (status != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                DisposableEffect(auth) {
                    val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                        val user = firebaseAuth.currentUser
                        currentUser = user
                        if (user == null) {
                            currentScreen = "login"
                        } else if (currentScreen == "login" || currentScreen == "signup") {
                            currentScreen = "products"
                        }
                    }
                    auth.addAuthStateListener(authListener)
                    onDispose { auth.removeAuthStateListener(authListener) }
                }

                LaunchedEffect(currentUser) {
                    if (currentUser != null) {
                        database.addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                val items = mutableListOf<AdminProduct>()
                                for (child in snapshot.children) {
                                    try {
                                        child.getValue(AdminProduct::class.java)?.let {
                                            items.add(it.copy(id = child.key ?: ""))
                                        }
                                    } catch (e: Exception) {
                                        Log.e("Firebase", "Product Error: ${e.message}")
                                    }
                                }
                                productList = items
                            }
                            override fun onCancelled(error: DatabaseError) {}
                        })

                        ordersDatabase.addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                val items = mutableListOf<Order>()
                                for (child in snapshot.children) {
                                    try {
                                        val map = child.value as? Map<*, *>
                                        if (map != null) {
                                            val customerMap = (map["customer"] ?: map["user"]) as? Map<*, *>
                                            val addrMap = (map["address"] ?: map["shippingAddress"]) as? Map<*, *>
                                            
                                            fun getVal(vararg keys: String): String {
                                                for (k in keys) {
                                                    val v = map[k] ?: customerMap?.get(k) ?: addrMap?.get(k)
                                                    if (v != null) return v.toString()
                                                }
                                                return ""
                                            }

                                            val phone = getVal("phone", "phoneNumber", "contact", "mobile")
                                            val city = getVal("city", "town", "location")
                                            val pincode = getVal("pincode", "zip", "zipcode")
                                            
                                            val rawProducts = map["products"] ?: map["items"] ?: map["cart"]
                                            val productsList = when (rawProducts) {
                                                is List<*> -> rawProducts.mapNotNull { it as? Map<String, Any> }
                                                is Map<*, *> -> rawProducts.values.mapNotNull { it as? Map<String, Any> }
                                                else -> null
                                            }

                                            items.add(Order(
                                                id = child.key ?: "",
                                                orderId = getVal("orderId", "id"),
                                                orderNumber = getVal("orderNumber", "order_id"),
                                                customerName = getVal("customerName", "name", "displayName"),
                                                customerEmail = getVal("customerEmail", "email"),
                                                phone = phone,
                                                address = if (map["address"] is String) map["address"].toString() else getVal("addressLine1", "street"),
                                                city = city,
                                                state = getVal("state", "region"),
                                                pincode = pincode,
                                                date = getVal("date", "order_date"),
                                                time = getVal("time", "order_time"),
                                                orderTimestamp = (map["orderTimestamp"] ?: map["timestamp"])?.toString()?.toLongOrNull() ?: 0L,
                                                estimatedDelivery = getVal("estimatedDelivery", "delivery_date"),
                                                shippingType = getVal("shippingType", "deliveryMethod"),
                                                paymentMethod = getVal("paymentMethod", "payment"),
                                                itemCount = (map["itemCount"] ?: map["totalItems"] ?: productsList?.size)?.toString()?.toIntOrNull() ?: 0,
                                                total = getVal("total", "amount", "totalPrice"),
                                                status = map["status"]?.toString() ?: "Pending",
                                                products = productsList
                                            ))
                                        }
                                    } catch (e: Exception) {
                                        Log.e("Firebase", "Order Error: ${e.message}")
                                    }
                                }
                                
                                if (!isInitialLoad && items.size > orderList.size) {
                                    showNotification(items.last())
                                }
                                isInitialLoad = false
                                orderList = items
                            }
                            override fun onCancelled(error: DatabaseError) {}
                        })

                        categoriesDatabase.addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                val items = mutableListOf<String>()
                                for (child in snapshot.children) {
                                    child.getValue(String::class.java)?.let { items.add(it) }
                                }
                                if (items.isEmpty()) {
                                    val defaults = listOf("Accessories", "Household", "Personal Care", "Beverages")
                                    defaults.forEach { categoriesDatabase.push().setValue(it) }
                                }
                                categoryList = items
                            }
                            override fun onCancelled(error: DatabaseError) {}
                        })

                        settingsDatabase.child("storeName").addValueEventListener(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                snapshot.getValue(String::class.java)?.let { storeName = it }
                            }
                            override fun onCancelled(error: DatabaseError) {}
                        })
                    } else {
                        productList = emptyList()
                        orderList = emptyList()
                        categoryList = emptyList()
                        isInitialLoad = true
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = currentScreen !in listOf("login", "signup"),
                    drawerContent = {
                        if (currentScreen !in listOf("login", "signup")) {
                            ModalDrawerSheet {
                                Box(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                                    Column {
                                        Icon(Icons.Default.Storefront, null, modifier = Modifier.size(48.dp))
                                        Spacer(Modifier.height(12.dp))
                                        Text(storeName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text(currentUser?.email ?: "", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                HorizontalDivider()
                                Spacer(Modifier.height(12.dp))
                                NavigationDrawerItem(
                                    label = { Text("Inventory") },
                                    selected = currentScreen == "products",
                                    onClick = { currentScreen = "products"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.Inventory, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Orders") },
                                    selected = currentScreen == "orders",
                                    onClick = { currentScreen = "orders"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.LocalShipping, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Reports") },
                                    selected = currentScreen == "reports",
                                    onClick = { currentScreen = "reports"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.BarChart, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Staff") },
                                    selected = currentScreen == "staff",
                                    onClick = { currentScreen = "staff"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.Badge, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                NavigationDrawerItem(
                                    label = { Text("Setup") },
                                    selected = currentScreen == "setup",
                                    onClick = { currentScreen = "setup"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.Settings, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Profile") },
                                    selected = currentScreen == "profile",
                                    onClick = { currentScreen = "profile"; scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.Default.Person, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Logout") },
                                    selected = false,
                                    onClick = { auth.signOut(); scope.launch { drawerState.close() } },
                                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        when (currentScreen) {
                            "products" -> ProductScreen(
                                storeName = storeName,
                                products = productList,
                                categories = categoryList,
                                onAddItemClick = { productToEditAdmin = null; currentScreen = "add_product" },
                                onEditClick = { product -> productToEditAdmin = product; currentScreen = "add_product" },
                                onProfileClick = { currentScreen = "profile" },
                                onScanClick = { currentScreen = "scanner" },
                                onReportsClick = { currentScreen = "reports" },
                                onStaffClick = { currentScreen = "staff" },
                                onOrdersClick = { currentScreen = "orders" },
                                onEditCategoriesClick = { showCategoryDialog = true },
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onSetupClick = { currentScreen = "setup" }
                            )
                            "setup" -> SetupScreen(
                                currentStoreName = storeName,
                                onBackClick = { currentScreen = "products" },
                                onSaveClick = { newName ->
                                    settingsDatabase.child("storeName").setValue(newName)
                                    Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
                                    currentScreen = "products"
                                },
                                onTestNotification = {
                                    showNotification(Order(orderNumber = "#TEST-001", customerName = "Test Customer", total = "₹0.00"))
                                }
                            )
                            "orders" -> OrdersScreen(
                                storeName = storeName,
                                orders = orderList,
                                onStatusUpdate = { order, newStatus ->
                                    ordersDatabase.child(order.id).child("status").setValue(newStatus)
                                },
                                onInventoryClick = { currentScreen = "products" },
                                onReportsClick = { currentScreen = "reports" },
                                onStaffClick = { currentScreen = "staff" },
                                onProfileClick = { currentScreen = "profile" },
                                onMenuClick = { scope.launch { drawerState.open() } }
                            )
                            "reports" -> ReportsScreen(
                                products = productList,
                                onInventoryClick = { currentScreen = "products" },
                                onStaffClick = { currentScreen = "staff" },
                                onProfileClick = { currentScreen = "profile" }
                            )
                            "staff" -> StaffScreen(
                                onInventoryClick = { currentScreen = "products" },
                                onReportsClick = { currentScreen = "reports" },
                                onProfileClick = { currentScreen = "profile" }
                            )
                            "scanner" -> ScannerScreen(
                                onBarcodeScanned = { barcode ->
                                    val product = productList.find { it.sku == barcode }
                                    if (product != null) {
                                        productToEditAdmin = product
                                        currentScreen = "add_product"
                                    } else {
                                        productToEditAdmin = AdminProduct(sku = barcode)
                                        currentScreen = "add_product"
                                    }
                                },
                                onBackClick = { currentScreen = "products" }
                            )
                            "add_product" -> AddProductScreen(
                                productToEdit = productToEditAdmin,
                                categories = categoryList,
                                onBackClick = { currentScreen = "products" },
                                onSaveClick = { savedProduct, imageUri ->
                                    val key = savedProduct.id.ifEmpty { database.push().key ?: "" }
                                    if (imageUri != null) {
                                        storage.child("$key.jpg").putFile(imageUri).addOnSuccessListener { task ->
                                            task.metadata?.reference?.downloadUrl?.addOnSuccessListener { url ->
                                                database.child(key).setValue(savedProduct.copy(id = key, imageUrl = url.toString()))
                                                currentScreen = "products"
                                            }
                                        }
                                    } else {
                                        database.child(key).setValue(savedProduct.copy(id = key))
                                        currentScreen = "products"
                                    }
                                }
                            )
                            "profile" -> ProfileScreen(
                                user = currentUser,
                                isDarkMode = isDarkMode,
                                onDarkModeToggle = { isDarkMode = it },
                                onSignOutClick = { auth.signOut() },
                                onInventoryClick = { currentScreen = "products" },
                                onReportsClick = { currentScreen = "reports" },
                                onStaffClick = { currentScreen = "staff" },
                                onChangePasswordClick = { currentUser?.email?.let { auth.sendPasswordResetEmail(it) } },
                                onTwoFactorAuthClick = { Toast.makeText(context, "Check Firebase Console", Toast.LENGTH_SHORT).show() }
                            )
                            "signup" -> SignUpScreen(onLoginClick = { currentScreen = "login" }, onSignUpSuccess = { currentScreen = "products" })
                            else -> LoginScreen(onSignUpClick = { currentScreen = "signup" }, onLoginSuccess = { currentScreen = "products" })
                        }
                    }
                }
                
                if (showCategoryDialog) {
                    CategoryDialog(
                        categories = categoryList,
                        onDismiss = { showCategoryDialog = false },
                        onAddCategory = { newCat ->
                            if (newCat.isNotBlank() && !categoryList.contains(newCat)) {
                                categoriesDatabase.push().setValue(newCat)
                            }
                        },
                        onDeleteCategory = { cat ->
                            categoriesDatabase.orderByValue().equalTo(cat).addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(snapshot: DataSnapshot) {
                                    for (child in snapshot.children) child.ref.removeValue()
                                }
                                override fun onCancelled(error: DatabaseError) {}
                            })
                        }
                    )
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "New Orders"
            val descriptionText = "Notifications for new customer orders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(order: Order) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("New Order Received!")
            .setContentText("Order ${order.orderNumber} from ${order.customerName} for ${order.total}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}

@Composable
fun CategoryDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Categories", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("New Category") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = {
                            onAddCategory(newCategoryName)
                            newCategoryName = ""
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(items = categories) { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category)
                            IconButton(onClick = { onDeleteCategory(category) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
