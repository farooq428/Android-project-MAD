package com.example.foodline

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderManager {

    val orders = mutableListOf<Order>()

    private var nextOrderIdNumber = 1001

    init {
        // Initial sample orders for demonstration
        orders.add(
            Order(
                orderId = "#ORD-1001",
                customerName = "Ali Khan",
                customerPhone = "03001234567",
                deliveryAddress = "House 12, Street 5, Gulberg, Lahore",
                items = listOf(
                    OrderItem("Chicken Pizza", 850, 1),
                    OrderItem("Zinger Burger", 450, 2)
                ),
                totalAmount = 1750,
                orderDate = "Today, 12:30 PM",
                status = "Preparing"
            )
        )
        orders.add(
            Order(
                orderId = "#ORD-1002",
                customerName = "Sara Ahmed",
                customerPhone = "03129876543",
                deliveryAddress = "Flat 4B, Falcon Complex, Karachi",
                items = listOf(
                    OrderItem("Chicken Broast", 600, 2)
                ),
                totalAmount = 1200,
                orderDate = "Yesterday, 08:15 PM",
                status = "Ready"
            )
        )
        nextOrderIdNumber = 1003
    }

    fun createOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        cartItems: List<CartItem>
    ): Order {
        val orderItems = cartItems.map { OrderItem(it.name, it.price, it.quantity) }
        val total = cartItems.sumOf { it.price * it.quantity }
        val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val order = Order(
            orderId = "#ORD-$nextOrderIdNumber",
            customerName = customerName,
            customerPhone = customerPhone,
            deliveryAddress = deliveryAddress,
            items = orderItems,
            totalAmount = total,
            orderDate = currentDate,
            status = "Pending"
        )

        nextOrderIdNumber++
        orders.add(0, order)
        return order
    }
}
