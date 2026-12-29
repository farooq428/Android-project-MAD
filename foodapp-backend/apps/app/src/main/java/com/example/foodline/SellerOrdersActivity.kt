package com.example.foodline

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SellerOrdersActivity : AppCompatActivity() {

    private lateinit var sellerOrdersContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seller_orders)

        sellerOrdersContainer = findViewById(R.id.sellerOrdersContainer)
        val btnBack = findViewById<Button>(R.id.btnBackFromSellerOrders)

        btnBack.setOnClickListener {
            finish()
        }

        displaySellerOrders()
    }

    private fun displaySellerOrders() {
        sellerOrdersContainer.removeAllViews()

        val ordersList = OrderManager.orders

        if (ordersList.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No orders placed yet."
            emptyText.textSize = 16f
            emptyText.setTextColor(0xFF667085.toInt())
            emptyText.setPadding(0, 40, 0, 40)
            sellerOrdersContainer.addView(emptyText)
            return
        }

        val inflater = LayoutInflater.from(this)

        for (order in ordersList) {
            val itemView = inflater.inflate(R.layout.item_seller_order, sellerOrdersContainer, false)

            val tvOrderId = itemView.findViewById<TextView>(R.id.tvSellerOrderId)
            val tvOrderDate = itemView.findViewById<TextView>(R.id.tvSellerOrderDate)
            val tvOrderStatus = itemView.findViewById<TextView>(R.id.tvSellerOrderStatus)
            val tvOrderTotal = itemView.findViewById<TextView>(R.id.tvSellerOrderTotal)
            val tvCustomerInfo = itemView.findViewById<TextView>(R.id.tvSellerCustomerInfo)
            val tvOrderItems = itemView.findViewById<TextView>(R.id.tvSellerOrderItems)

            val btnAccept = itemView.findViewById<Button>(R.id.btnStatusAccept)
            val btnPrepare = itemView.findViewById<Button>(R.id.btnStatusPrepare)
            val btnReady = itemView.findViewById<Button>(R.id.btnStatusReady)

            tvOrderId.text = order.orderId
            tvOrderDate.text = order.orderDate
            tvOrderStatus.text = "Status: ${order.status}"
            tvOrderTotal.text = "Total: Rs. ${order.totalAmount}"

            tvCustomerInfo.text = "Customer: ${order.customerName} (${order.customerPhone})\nAddress: ${order.deliveryAddress}"

            val itemsSummary = StringBuilder("Items: ")
            for (item in order.items) {
                itemsSummary.append("${item.name} x ${item.quantity}, ")
            }
            tvOrderItems.text = itemsSummary.toString().removeSuffix(", ")

            btnAccept.setOnClickListener {
                order.status = "Accepted"
                Toast.makeText(this, "Order ${order.orderId} Accepted", Toast.LENGTH_SHORT).show()
                displaySellerOrders()
            }

            btnPrepare.setOnClickListener {
                order.status = "Preparing"
                Toast.makeText(this, "Order ${order.orderId} is Preparing", Toast.LENGTH_SHORT).show()
                displaySellerOrders()
            }

            btnReady.setOnClickListener {
                order.status = "Ready"
                Toast.makeText(this, "Order ${order.orderId} marked as Ready", Toast.LENGTH_SHORT).show()
                displaySellerOrders()
            }

            sellerOrdersContainer.addView(itemView)
        }
    }
}
