package com.example.gymlog


// Tree: Workout -> Exercises -> Sets
data class GymSet(val id: String, var weight: Double, var reps: Int)

data class Exercise(val id: String, var name: String, val sets: MutableList<GymSet> = mutableListOf())

data class Workout(
    val id: String,
    val date: String,
    val day: String,
    val exercises: MutableList<Exercise> = mutableListOf()
) {
    // Total volume = sum of weight x reps
    fun volume() = exercises.sumOf { e -> e.sets.sumOf { it.weight * it.reps } }
    fun setCount() = exercises.sumOf { it.sets.size }
}
