package com.example.gymlog

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class WorkoutActivity : AppCompatActivity() {
    private lateinit var storage: Storage
    private lateinit var workouts: MutableList<Workout>
    private lateinit var adapter: SetAdapter
    private val days = listOf("Push", "Pull", "Legs")
    private var day = days[0]
    private val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout)
        storage = Storage(this)
        workouts = storage.loadWorkouts()

        adapter = SetAdapter({ showSetDialog(it) }, { confirmDelete(it) })
        val list = findViewById<RecyclerView>(R.id.rvSets)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter

        val spinner = findViewById<Spinner>(R.id.spDay)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, days)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                day = days[position]
                refresh()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener { showSetDialog(null) }
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun current() = workouts.find { it.date == today && it.day == day }

    private fun refresh() {
        val workout = current()
        adapter.submit(workout)
        findViewById<TextView>(R.id.tvSummary).text =
            "$today | Sets: ${workout?.setCount() ?: 0} | Volume: ${workout?.volume() ?: 0.0} kg"
    }

    // Best set of this exercise in the most recent earlier session
    private fun lastBest(name: String): GymSet? = workouts
        .filter { it.date < today }
        .sortedByDescending { it.date }
        .firstNotNullOfOrNull { w ->
            w.exercises.find { it.name.equals(name, ignoreCase = true) }
                ?.sets?.maxByOrNull { it.weight }
        }

    // Custom dialog used for both adding and editing
    private fun showSetDialog(row: SetRow?) {
        val view = layoutInflater.inflate(R.layout.dialog_set, null)
        val etExercise = view.findViewById<EditText>(R.id.etExercise)
        val etKg = view.findViewById<EditText>(R.id.etKg)
        val etReps = view.findViewById<EditText>(R.id.etReps)
        val tvLast = view.findViewById<TextView>(R.id.tvLast)

        etExercise.doAfterTextChanged {
            val last = lastBest(it.toString().trim())
            tvLast.text = if (last == null) "" else "Last time: ${last.weight} kg x ${last.reps}"
        }
        if (row != null) {
            etExercise.setText(row.exercise.name)
            etExercise.isEnabled = false
            etKg.setText(row.set.weight.toString())
            etReps.setText(row.set.reps.toString())
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (row == null) "Add set" else "Edit set")
            .setView(view)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()

        // Set here so the dialog stays open when input is wrong
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = etExercise.text.toString().trim()
            val kg = etKg.text.toString().toDoubleOrNull()
            val reps = etReps.text.toString().toIntOrNull()
            when {
                name.isEmpty() -> etExercise.error = "Required"
                kg == null || kg < 0 || kg > 500 -> etKg.error = "Enter 0 to 500"
                reps == null || reps !in 1..100 -> etReps.error = "Enter 1 to 100"
                else -> {
                    saveSet(row, name, kg, reps)
                    dialog.dismiss()
                }
            }
        }
    }

    private fun saveSet(row: SetRow?, name: String, kg: Double, reps: Int) {
        val last = lastBest(name)
        if (row != null) {
            row.set.weight = kg
            row.set.reps = reps
        } else {
            val workout = current() ?: Workout(newId(), today, day).also { workouts.add(it) }
            val exercise = workout.exercises.find { it.name.equals(name, ignoreCase = true) }
                ?: Exercise(newId(), name).also { workout.exercises.add(it) }
            exercise.sets.add(GymSet(newId(), kg, reps))
        }
        storage.saveWorkouts(workouts)
        refresh()
        showMessage(
            when {
                last == null -> "Set saved"
                kg > last.weight -> "New progress! Heavier than last time"
                kg == last.weight -> "Same weight as last time"
                else -> "Lighter than last time. Keep going"
            }
        )
    }

    private fun confirmDelete(row: SetRow) {
        AlertDialog.Builder(this)
            .setTitle("Delete set")
            .setMessage("Are you sure you want to delete this set?")
            .setPositiveButton("Delete") { _, _ ->
                row.exercise.sets.remove(row.set)
                current()?.exercises?.removeAll { it.sets.isEmpty() }
                storage.saveWorkouts(workouts)
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun newId() = UUID.randomUUID().toString()
}
