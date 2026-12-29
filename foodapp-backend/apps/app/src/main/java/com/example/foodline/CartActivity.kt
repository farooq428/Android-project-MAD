package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CartActivity : AppCompatActivity() {

    private lateinit var cartItemsContainer: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button
    private lateinit var btnContinueShopping: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        cartItemsContainer = findViewById(R.id.cartItemsContainer)
        tvTotal = findViewById(R.id.tvTotal)
        btnCheckout = findViewById(R.id.btnCheckout)
        btnContinueShopping = findViewById(R.id.btnContinueShopping)

        btnContinueShopping.setOnClickListener {
            finish()
        }

        btnCheckout.setOnClickListener {
            if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, CheckoutActivity::class.java)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshCartUI()
    }

    private fun refreshCartUI() {
        cartItemsContainer.removeAllViews()

        if (CartManager.items.isEmpty()) {
            val emptyTextView = TextView(this)
            emptyTextView.text = "Your cart is empty."
            emptyTextView.textSize = 16f
            emptyTextView.setTextColor(0xFF667085.toInt())
            emptyTextView.setPadding(0, 40, 0, 40)
            cartItemsContainer.addView(emptyTextView)
        } else {
            val inflater = LayoutInflater.from(this)
            for (item in CartManager.items) {
                val itemView = inflater.inflate(R.layout.item_cart, cartItemsContainer, false)

                val tvName = itemView.findViewById<TextView>(R.id.tvCartItemName)
                val tvPrice = itemView.findViewById<TextView>(R.id.tvCartItemPrice)
                val tvQuantity = itemView.findViewById<TextView>(R.id.tvQuantity)
                val btnMinus = itemView.findViewById<Button>(R.id.btnMinus)
                val btnPlus = itemView.findViewById<Button>(R.id.btnPlus)
                val btnRemove = itemView.findViewById<Button>(R.id.btnRemoveItem)

                tvName.text = item.name
                tvPrice.text = "Rs. ${item.price} x ${item.quantity} = Rs. ${item.price * item.quantity}"
                tvQuantity.text = item.quantity.toString()

                btnPlus.setOnClickListener {
                    CartManager.increaseQuantity(item)
                    refreshCartUI()
                }

                btnMinus.setOnClickListener {
                    CartManager.decreaseQuantity(item)
                    refreshCartUI()
                }

                btnRemove.setOnClickListener {
                    CartManager.removeItem(item)
                    refreshCartUI()
                }

                cartItemsContainer.addView(itemView)
            }
        }

        tvTotal.text = "Total: Rs. ${CartManager.getTotal()}"
    }
}
