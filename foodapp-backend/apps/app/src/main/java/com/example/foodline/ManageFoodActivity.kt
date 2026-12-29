package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ManageFoodActivity : AppCompatActivity() {

    private lateinit var manageFoodContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_food)

        manageFoodContainer = findViewById(R.id.manageFoodContainer)

        val btnAddNewFood = findViewById<Button>(R.id.btnAddNewFood)
        val btnBackSellerDash = findViewById<Button>(R.id.btnBackSellerDash)

        btnAddNewFood.setOnClickListener {
            val intent = Intent(this, AddFoodActivity::class.java)
            startActivity(intent)
        }

        btnBackSellerDash.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        displayManageFoodList()
    }

    private fun displayManageFoodList() {
        manageFoodContainer.removeAllViews()

        val foodList = FoodManager.items

        if (foodList.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No food items listed."
            emptyText.textSize = 16f
            emptyText.setTextColor(0xFF667085.toInt())
            emptyText.setPadding(0, 40, 0, 40)
            manageFoodContainer.addView(emptyText)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (food in foodList) {
            val itemView = inflater.inflate(R.layout.item_manage_food, manageFoodContainer, false)

            val tvName = itemView.findViewById<TextView>(R.id.tvManageFoodName)
            val tvCategory = itemView.findViewById<TextView>(R.id.tvManageFoodCategory)
            val tvPrice = itemView.findViewById<TextView>(R.id.tvManageFoodPrice)
            val tvDesc = itemView.findViewById<TextView>(R.id.tvManageFoodDesc)
            val btnEdit = itemView.findViewById<Button>(R.id.btnEditFood)
            val btnDelete = itemView.findViewById<Button>(R.id.btnDeleteFood)

            tvName.text = food.name
            tvCategory.text = "Category: ${food.category}"
            tvPrice.text = "Rs. ${food.price}"
            tvDesc.text = food.description

            btnEdit.setOnClickListener {
                val intent = Intent(this, AddFoodActivity::class.java)
                intent.putExtra("food_id", food.id)
                startActivity(intent)
            }

            btnDelete.setOnClickListener {
                FoodManager.deleteFood(food.id)
                Toast.makeText(this, "${food.name} deleted", Toast.LENGTH_SHORT).show()
                displayManageFoodList()
            }

            manageFoodContainer.addView(itemView)
        }
    }
}
