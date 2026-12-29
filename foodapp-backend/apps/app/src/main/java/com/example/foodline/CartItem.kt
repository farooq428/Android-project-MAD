package com.example.foodline

data class CartItem(
    val name: String,
    val price: Int,
    var quantity: Int = 1
)
