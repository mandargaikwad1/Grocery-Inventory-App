package com.mandar.store.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mandar.store.ui.theme.StoreTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    productToEdit: AdminProduct? = null,
    categories: List<String> = emptyList(),
    onBackClick: () -> Unit,
    onSaveClick: (AdminProduct, Uri?) -> Unit,
    modifier: Modifier = Modifier
) {
    var productName by remember { mutableStateOf(productToEdit?.title ?: "") }
    var skuField by remember { mutableStateOf(productToEdit?.sku ?: "") } 
    var category by remember { mutableStateOf(productToEdit?.category ?: "") }
    var actualPrice by remember { mutableStateOf(productToEdit?.actualPrice?.replace("₹", "")?.trim() ?: "") }
    var discountPrice by remember { mutableStateOf(productToEdit?.discountPrice?.replace("₹", "")?.trim() ?: "") }
    var quantity by remember { mutableStateOf(productToEdit?.quantity ?: "") }
    var stock by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "") }
    
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val existingImageUrl = productToEdit?.imageUrl ?: ""

    var expanded by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    val darkGreen = Color(0xFF0F2929)
    val isEditing = productToEdit != null && productToEdit.id.isNotEmpty()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Product" else "Add Product", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = darkGreen)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val stockInt = stock.toIntOrNull() ?: 0
                            val formattedActualPrice = if (actualPrice.isNotEmpty()) "₹$actualPrice" else ""
                            val formattedDiscountPrice = if (discountPrice.isNotEmpty()) "₹$discountPrice" else ""
                            
                            onSaveClick(
                                AdminProduct(
                                    id = productToEdit?.id ?: "",
                                    sku = skuField,
                                    category = category.ifEmpty { "Other" },
                                    title = productName,
                                    price = formattedDiscountPrice.ifEmpty { formattedActualPrice }, 
                                    actualPrice = formattedActualPrice,
                                    discountPrice = formattedDiscountPrice,
                                    quantity = quantity,
                                    stock = stockInt,
                                    imageRes = productToEdit?.imageRes ?: com.mandar.store.R.drawable.product,
                                    imageUrl = existingImageUrl
                                ),
                                selectedImageUri
                            )
                        },
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = darkGreen)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEditing) "Update Product" else "Save Product")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Upload Image Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(
                        width = 1.dp,
                        color = Color.LightGray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (selectedImageUri != null || existingImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = selectedImageUri ?: existingImageUrl,
                        contentDescription = "Product Image",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AddAPhoto,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Upload Product Image", fontWeight = FontWeight.Bold)
                        Text(
                            "Tap to select from gallery",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // General Information Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("General Information", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    
                    Text("Product Name", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        placeholder = { Text("e.g. Parle-G Biscuits", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Text("Product Quantity (e.g. 250g, 1kg)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        placeholder = { Text("e.g. 250 grams", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Text("SKU / Barcode ID", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = skuField,
                        onValueChange = { skuField = it },
                        placeholder = { Text("G-STO-001", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Text("Category", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            placeholder = { Text("Select or Type Category", color = Color.LightGray) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categories.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        category = selectionOption
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Inventory & Pricing Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Inventory & Pricing", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Actual Price", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            OutlinedTextField(
                                value = actualPrice,
                                onValueChange = { actualPrice = it },
                                placeholder = { Text("0.00", color = Color.LightGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                prefix = { Text("₹ ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Discount Price", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            OutlinedTextField(
                                value = discountPrice,
                                onValueChange = { discountPrice = it },
                                placeholder = { Text("0.00", color = Color.LightGray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                prefix = { Text("₹ ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }

                    Text("Initial Stock Quantity", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        placeholder = { Text("0", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }

            // Admin Tips Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1D5DB).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info, 
                            contentDescription = null, 
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Admin Tips", fontWeight = FontWeight.Bold)
                    }
                    TipItem("Prices are in Rupees (₹).")
                    TipItem("Quantity field can include units like 'g', 'kg', 'ml'.")
                    TipItem("Discount price is what the customer will pay.")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun TipItem(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Default.CheckCircle, 
            contentDescription = null, 
            modifier = Modifier.size(16.dp).padding(top = 2.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun AddProductScreenPreview() {
    StoreTheme {
        AddProductScreen(onBackClick = {}, onSaveClick = { _, _ -> })
    }
}
