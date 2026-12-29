package com.example.foodline

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OrdersActivity : AppCompatActivity() {

    private lateinit var ordersContainer: LinearLayout
    private lateinit var btnBackHome: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_orders)

        ordersContainer = findViewById(R.id.ordersContainer)
        btnBackHome = findViewById(R.id.btnBackHome)

        btnBackHome.setOnClickListener {
            finish()
        }

        displayOrders()
    }

    private fun displayOrders() {
        ordersContainer.removeAllViews()

        val ordersList = OrderManager.orders

        if (ordersList.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No orders found."
            emptyText.textSize = 16f
            emptyText.setTextColor(0xFF667085.toInt())
            emptyText.setPadding(0, 40, 0, 40)
            ordersContainer.addView(emptyText)
        } else {
            val inflater = LayoutInflater.from(this)

            for (order in ordersList) {
                val itemView = inflater.inflate(R.layout.item_order, ordersContainer, false)

                val tvOrderId = itemView.findViewById<TextView>(R.id.tvOrderId)
                val tvOrderDate = itemView.findViewById<TextView>(R.id.tvOrderDate)
                val tvOrderStatus = itemView.findViewById<TextView>(R.id.tvOrderStatus)
                val tvOrderTotal = itemView.findViewById<TextView>(R.id.tvOrderTotal)
                val tvOrderItems = itemView.findViewById<TextView>(R.id.tvOrderItems)
                val tvOrderAddress = itemView.findViewById<TextView>(R.id.tvOrderAddress)

                tvOrderId.text = order.orderId
                tvOrderDate.text = order.orderDate
                tvOrderStatus.text = "Status: ${order.status}"
                tvOrderTotal.text = "Rs. ${order.totalAmount}"

                val itemsSummary = StringBuilder()
                for (item in order.items) {
                    itemsSummary.append("• ${item.name} x ${item.quantity} (Rs. ${item.price * item.quantity})\n")
                }
                tvOrderItems.text = itemsSummary.toString().trim()

                tvOrderAddress.text = "${order.customerName} (${order.customerPhone})\n${order.deliveryAddress}"

                ordersContainer.addView(itemView)
            }
        }
    }
}
