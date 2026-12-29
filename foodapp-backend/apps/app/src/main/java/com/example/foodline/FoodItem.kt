package com.example.foodline

data class FoodItem(
    val id: String,
    var name: String,
    var description: String,
    var price: Int,
    var category: String,
    val sellerName: String = "Pizza House"
)
