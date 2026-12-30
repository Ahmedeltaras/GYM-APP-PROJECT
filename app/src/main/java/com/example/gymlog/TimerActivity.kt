package com.example.gymlog

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TimerActivity : AppCompatActivity() {
    private var timer: CountDownTimer? = null
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer)
        val time = findViewById<TextView>(R.id.tvTime)
        val input = findViewById<EditText>(R.id.etSeconds)

        fun show(seconds: Long) {
            time.text = "%02d:%02d".format(seconds / 60, seconds % 60)
        }

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val seconds = input.text.toString().ifEmpty { "90" }.toLongOrNull()
            if (seconds == null || seconds !in 1L..600L) {
                showMessage("Enter 1 to 600 seconds")
                return@setOnClickListener
            }
            timer?.cancel()
            timer = object : CountDownTimer(seconds * 1000, 250) {
                override fun onTick(millisLeft: Long) = show((millisLeft + 999) / 1000)
                override fun onFinish() {
                    show(0)
                    tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1000)
                    showMessage("Rest over. Next set!")
                }
            }.start()
        }
        findViewById<Button>(R.id.btnStop).setOnClickListener {
            timer?.cancel()
            show(90)
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    override fun onDestroy() {
        timer?.cancel()
        tone.release()
        super.onDestroy()
    }
}
