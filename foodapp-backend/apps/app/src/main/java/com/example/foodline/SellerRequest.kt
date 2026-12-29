package com.example.foodline

data class SellerRequest(
    val id: String,
    val sellerName: String,
    val businessName: String,
    val email: String,
    val phone: String,
    var status: String
)
