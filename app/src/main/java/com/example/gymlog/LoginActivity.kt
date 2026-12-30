package com.example.gymlog

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        val storage = Storage(this)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            when {
                !Validator.email(email) -> showMessage("Enter a valid email")
                !Validator.password(password) -> showMessage("Password needs 8+ characters with letters and numbers")
                !storage.checkLogin(email, password) -> showMessage("Wrong email or password. New here? Create an account.")
                else -> {
                    storage.loggedIn = true
                    openAsRoot(HomeActivity::class.java)
                }
            }
        }
        findViewById<Button>(R.id.btnSignUp).setOnClickListener { open(SignUpActivity::class.java) }
    }
}
