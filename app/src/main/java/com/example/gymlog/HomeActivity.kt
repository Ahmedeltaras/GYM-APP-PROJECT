package com.example.gymlog

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        findViewById<Button>(R.id.btnWorkout).setOnClickListener { open(WorkoutActivity::class.java) }
        findViewById<Button>(R.id.btnBmi).setOnClickListener { open(BmiActivity::class.java) }
        findViewById<Button>(R.id.btnTimer).setOnClickListener { open(TimerActivity::class.java) }
        findViewById<Button>(R.id.btnPhotos).setOnClickListener { open(PhotosActivity::class.java) }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Storage(this).loggedIn = false
            openAsRoot(LoginActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()
        val storage = Storage(this)
        val workouts = storage.loadWorkouts().filter { it.setCount() > 0 }
        findViewById<TextView>(R.id.tvWelcome).text = "Hi, ${storage.userName}"
        findViewById<TextView>(R.id.tvStats).text =
            if (workouts.isEmpty()) "No workouts yet. Log your first set!"
            else "Workouts: ${workouts.size}\nTotal sets: ${workouts.sumOf { it.setCount() }}"
    }
}
