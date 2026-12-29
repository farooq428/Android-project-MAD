package com.example.foodline

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddFoodActivity : AppCompatActivity() {

    private var editingFoodId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_food)

        val tvTitle = findViewById<TextView>(R.id.tvAddFoodTitle)
        val etName = findViewById<EditText>(R.id.etFoodName)
        val etDesc = findViewById<EditText>(R.id.etFoodDesc)
        val etPrice = findViewById<EditText>(R.id.etFoodPrice)
        val etCategory = findViewById<EditText>(R.id.etFoodCategory)

        val btnSave = findViewById<Button>(R.id.btnSaveFood)
        val btnCancel = findViewById<Button>(R.id.btnCancelFood)

        // Check if editing existing food item
        editingFoodId = intent.getStringExtra("food_id")
        if (editingFoodId != null) {
            val existingFood = FoodManager.items.find { it.id == editingFoodId }
            existingFood?.let {
                tvTitle.text = "Edit Food Item"
                etName.setText(it.name)
                etDesc.setText(it.description)
                etPrice.setText(it.price.toString())
                etCategory.setText(it.category)
            }
        }

        btnCancel.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()
            val category = etCategory.text.toString().trim()

            if (name.isEmpty() || desc.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toIntOrNull()
            if (price == null || price <= 0) {
                Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (editingFoodId != null) {
                FoodManager.updateFood(editingFoodId!!, name, desc, price, category)
                Toast.makeText(this, "Food item updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                FoodManager.addFood(name, desc, price, category, "Pizza House")
                Toast.makeText(this, "Food item added successfully", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
}
