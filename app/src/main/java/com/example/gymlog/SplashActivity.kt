package com.example.gymlog

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private val goNext = Runnable {
        val next = if (Storage(this).loggedIn) HomeActivity::class.java else LoginActivity::class.java
        openAsRoot(next)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            handler.removeCallbacks(goNext)
            goNext.run()
        }
    }

    override fun onStart() {
        super.onStart()
        handler.postDelayed(goNext, 2500)
    }

    override fun onStop() {
        handler.removeCallbacks(goNext)
        super.onStop()
    }
}
