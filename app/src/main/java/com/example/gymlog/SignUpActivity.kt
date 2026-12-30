package com.example.gymlog

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)
        fun field(id: Int) = findViewById<EditText>(id).text.toString().trim()

        findViewById<Button>(R.id.btnCreate).setOnClickListener {
            val name = field(R.id.etName)
            val email = field(R.id.etEmail)
            val phone = field(R.id.etPhone)
            val password = findViewById<EditText>(R.id.etPassword).text.toString()
            when {
                name.isEmpty() -> showMessage("Enter your name")
                !Validator.email(email) -> showMessage("Enter a valid email")
                !Validator.phone(phone) -> showMessage("Enter a valid Egyptian mobile number")
                !Validator.password(password) -> showMessage("Password needs 8+ characters with letters and numbers")
                else -> {
                    val storage = Storage(this)
                    storage.saveAccount(name, email, phone, password)
                    storage.loggedIn = true
                    Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show()
                    openAsRoot(HomeActivity::class.java)
                }
            }
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
