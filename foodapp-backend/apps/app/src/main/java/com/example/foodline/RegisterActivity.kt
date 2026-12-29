package com.example.foodline

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val name = findViewById<EditText>(R.id.etName)
        val email = findViewById<EditText>(R.id.etRegEmail)
        val phone = findViewById<EditText>(R.id.etPhone)
        val password = findViewById<EditText>(R.id.etRegPassword)

        val accountType = findViewById<RadioGroup>(
            R.id.rgAccountType
        )

        val createAccount = findViewById<Button>(
            R.id.btnCreateAccount
        )

        val backLogin = findViewById<Button>(
            R.id.btnBackLogin
        )

        createAccount.setOnClickListener {

            val userName = name.text.toString().trim()
            val userEmail = email.text.toString().trim()
            val userPhone = phone.text.toString().trim()
            val userPassword = password.text.toString()

            if (userName.isEmpty() ||
                userEmail.isEmpty() ||
                userPhone.isEmpty() ||
                userPassword.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Please fill all fields",
                    Toast.LENGTH_SHORT
                ).show()

            } else {
                val selectedId = accountType.checkedRadioButtonId

                val selectedRadio = findViewById<RadioButton>(
                    selectedId
                )

                val type = selectedRadio.text.toString()

                Toast.makeText(
                    this,
                    "$type registration UI working!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        backLogin.setOnClickListener {
            finish()
        }
    }
}
