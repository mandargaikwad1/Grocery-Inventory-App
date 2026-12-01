package com.mandar.store.ui

import com.mandar.store.R

data class AdminProduct(
    val id: String = "",
    val sku: String = "",
    val category: String = "",
    val title: String = "",
    val price: String = "", // This can represent the final selling price
    val actualPrice: String = "", // Original price
    val discountPrice: String = "", // Final price after discount
    val quantity: String = "", // e.g., "250g", "1kg"
    val stock: Int = 0,
    val soldCount: Int = 0,
    val imageRes: Int = R.drawable.product,
    val imageUrl: String = ""
)
