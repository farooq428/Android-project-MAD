package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var foodItemsContainer: LinearLayout
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        foodItemsContainer = findViewById(R.id.foodItemsContainer)
        etSearch = findViewById(R.id.etSearch)

        val btnOrders = findViewById<Button>(R.id.btnOrders)
        val btnCart = findViewById<Button>(R.id.btnCart)

        btnCart.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }

        btnOrders.setOnClickListener {
            val intent = Intent(this, OrdersActivity::class.java)
            startActivity(intent)
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                displayFoodItems(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        displayFoodItems(etSearch.text.toString())
    }

    private fun displayFoodItems(query: String = "") {
        foodItemsContainer.removeAllViews()

        val filteredList = if (query.trim().isEmpty()) {
            FoodManager.items
        } else {
            FoodManager.items.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.sellerName.contains(query, ignoreCase = true)
            }
        }

        if (filteredList.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No food items found"
            emptyText.textSize = 16f
            emptyText.setTextColor(0xFF667085.toInt())
            emptyText.setPadding(0, 40, 0, 40)
            foodItemsContainer.addView(emptyText)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (food in filteredList) {
            val itemView = inflater.inflate(R.layout.item_food, foodItemsContainer, false)

            val tvIcon = itemView.findViewById<TextView>(R.id.tvFoodIcon)
            val tvName = itemView.findViewById<TextView>(R.id.tvFoodName)
            val tvSeller = itemView.findViewById<TextView>(R.id.tvFoodSeller)
            val tvDesc = itemView.findViewById<TextView>(R.id.tvFoodDesc)
            val tvPrice = itemView.findViewById<TextView>(R.id.tvFoodPrice)
            val btnAddToCart = itemView.findViewById<Button>(R.id.btnAddToCart)

            tvIcon.text = getCategoryEmoji(food.category)
            tvName.text = food.name
            tvSeller.text = "Seller: ${food.sellerName}"
            tvDesc.text = food.description
            tvPrice.text = "Rs. ${food.price}"

            btnAddToCart.setOnClickListener {
                CartManager.addItem(food.name, food.price)
                Toast.makeText(this, "${food.name} added to cart", Toast.LENGTH_SHORT).show()
            }

            foodItemsContainer.addView(itemView)
        }
    }

    private fun getCategoryEmoji(category: String): String {
        return when (category.lowercase()) {
            "pizza" -> "🍕"
            "burgers", "burger" -> "🍔"
            "drinks", "beverage" -> "🥤"
            "fast food" -> "🍗"
            else -> "🍽️"
        }
    }
}
