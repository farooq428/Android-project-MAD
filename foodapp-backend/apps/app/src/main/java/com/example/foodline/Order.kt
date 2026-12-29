package com.example.foodline

data class Order(
    val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val items: List<OrderItem>,
    val totalAmount: Int,
    val orderDate: String,
    var status: String
)
