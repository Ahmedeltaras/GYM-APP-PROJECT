package com.example.gymlog

import android.app.Activity
import android.content.Intent
import android.util.Patterns
import android.view.View
import com.google.android.material.snackbar.Snackbar

fun Activity.open(screen: Class<*>) = startActivity(Intent(this, screen))

// Opens a screen and clears the back history (used for login and logout)
fun Activity.openAsRoot(screen: Class<*>) {
    startActivity(Intent(this, screen).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

fun Activity.showMessage(message: String) {
    Snackbar.make(findViewById<View>(android.R.id.content), message, Snackbar.LENGTH_LONG).show()
}

object Validator {
    fun email(value: String) = Patterns.EMAIL_ADDRESS.matcher(value).matches()
    fun password(value: String) =
        value.length >= 8 && value.any { it.isLetter() } && value.any { it.isDigit() }
    fun phone(value: String) = value.matches(Regex("01[0125][0-9]{8}"))
}
