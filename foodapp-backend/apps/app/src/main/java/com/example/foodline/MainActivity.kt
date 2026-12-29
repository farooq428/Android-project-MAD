package com.example.foodline

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val login = findViewById<Button>(R.id.btnLogin)
        val register = findViewById<Button>(R.id.btnRegister)
        val btnSellerPortal = findViewById<Button>(R.id.btnSellerPortal)
        val btnAdminPortal = findViewById<Button>(R.id.btnAdminPortal)

        login.setOnClickListener {
            val userEmail = email.text.toString().trim()
            val userPassword = password.text.toString()

            if (userEmail.isEmpty() || userPassword.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            } else {
                val intent = when {
                    userEmail.contains("seller", ignoreCase = true) -> {
                        Intent(this, SellerDashboardActivity::class.java)
                    }
                    userEmail.contains("admin", ignoreCase = true) -> {
                        Intent(this, AdminDashboardActivity::class.java)
                    }
                    else -> {
                        Intent(this, HomeActivity::class.java)
                    }
                }
                startActivity(intent)
            }
        }

        register.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnSellerPortal.setOnClickListener {
            val intent = Intent(this, SellerDashboardActivity::class.java)
            startActivity(intent)
        }

        btnAdminPortal.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
        }
    }
}
