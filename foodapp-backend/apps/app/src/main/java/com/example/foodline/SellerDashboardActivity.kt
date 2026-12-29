package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SellerDashboardActivity : AppCompatActivity() {

    private lateinit var tvTotalItems: TextView
    private lateinit var tvTotalOrders: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seller_dashboard)

        tvTotalItems = findViewById(R.id.tvTotalItems)
        tvTotalOrders = findViewById(R.id.tvTotalOrders)

        val btnAddFood = findViewById<Button>(R.id.btnAddFood)
        val btnManageFood = findViewById<Button>(R.id.btnManageFood)
        val btnSellerOrders = findViewById<Button>(R.id.btnSellerOrders)
        val btnSellerLogout = findViewById<Button>(R.id.btnSellerLogout)

        btnAddFood.setOnClickListener {
            val intent = Intent(this, AddFoodActivity::class.java)
            startActivity(intent)
        }

        btnManageFood.setOnClickListener {
            val intent = Intent(this, ManageFoodActivity::class.java)
            startActivity(intent)
        }

        btnSellerOrders.setOnClickListener {
            val intent = Intent(this, SellerOrdersActivity::class.java)
            startActivity(intent)
        }

        btnSellerLogout.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateDashboardStats()
    }

    private fun updateDashboardStats() {
        tvTotalItems.text = FoodManager.items.size.toString()
        tvTotalOrders.text = OrderManager.orders.size.toString()
    }
}
