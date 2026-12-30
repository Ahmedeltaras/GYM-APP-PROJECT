package com.example.gymlog

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BmiActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bmi)
        val result = findViewById<TextView>(R.id.tvResult)

        findViewById<Button>(R.id.btnCalc).setOnClickListener {
            val weight = findViewById<EditText>(R.id.etWeight).text.toString().toDoubleOrNull()
            val height = findViewById<EditText>(R.id.etHeight).text.toString().toDoubleOrNull()
            if (weight == null || height == null || weight !in 20.0..300.0 || height !in 100.0..250.0) {
                showMessage("Enter weight 20-300 kg and height 100-250 cm")
                return@setOnClickListener
            }
            val meters = height / 100
            val bmi = weight / (meters * meters)
            val category = when {
                bmi < 18.5 -> "Underweight"
                bmi < 25 -> "Normal"
                bmi < 30 -> "Overweight"
                else -> "Obese"
            }
            result.text = "BMI: %.1f\n%s".format(bmi, category)
        }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
