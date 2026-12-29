package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CheckoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val name = findViewById<EditText>(R.id.etCustomerName)
        val phone = findViewById<EditText>(R.id.etCustomerPhone)
        val address = findViewById<EditText>(R.id.etAddress)

        val summary = findViewById<TextView>(R.id.tvCheckoutSummary)
        val totalText = findViewById<TextView>(R.id.tvCheckoutTotal)
        val placeOrder = findViewById<Button>(R.id.btnPlaceOrder)

        // Display cart items
        val orderDetails = StringBuilder()

        for (item in CartManager.items) {
            orderDetails.append(
                "${item.name} x ${item.quantity} = Rs. ${item.price * item.quantity}\n\n"
            )
        }

        summary.text = orderDetails.toString()

        val total = CartManager.getTotal()
        totalText.text = "Total: Rs. $total"

        placeOrder.setOnClickListener {

            val customerName = name.text.toString().trim()
            val customerPhone = phone.text.toString().trim()
            val customerAddress = address.text.toString().trim()

            if (customerName.isEmpty() ||
                customerPhone.isEmpty() ||
                customerAddress.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill all delivery details",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (CartManager.items.isEmpty()) {

                Toast.makeText(
                    this,
                    "Your cart is empty",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Create and store order in OrderManager
                OrderManager.createOrder(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deliveryAddress = customerAddress,
                    cartItems = CartManager.items
                )

                // Clear cart after placing order
                CartManager.items.clear()

                Toast.makeText(
                    this,
                    "Order placed successfully! Total: Rs. $total",
                    Toast.LENGTH_LONG
                ).show()

                // Navigate to My Orders Screen
                val intent = Intent(this, OrdersActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }
}
