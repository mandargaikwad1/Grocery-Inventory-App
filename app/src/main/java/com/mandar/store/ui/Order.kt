package com.mandar.store.ui

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Order(
    val id: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val date: String = "",
    val time: String = "",
    val orderTimestamp: Long = 0,
    val estimatedDelivery: String = "",
    val shippingType: String = "",
    val paymentMethod: String = "",
    val itemCount: Int = 0,
    val total: String = "",
    val status: String = "Pending",
    val products: List<Map<String, Any>>? = null
)
