package com.example.gymlog

import android.content.Context
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

// Everything is saved on the phone with SharedPreferences
class Storage(context: Context) {
    private val prefs = context.getSharedPreferences("gymlog", Context.MODE_PRIVATE)

    var loggedIn: Boolean
        get() = prefs.getBoolean("loggedIn", false)
        set(value) = prefs.edit().putBoolean("loggedIn", value).apply()

    val userName: String get() = prefs.getString("name", "") ?: ""

    private fun hash(text: String) = MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray()).joinToString("") { "%02x".format(it) }

    fun saveAccount(name: String, email: String, phone: String, password: String) {
        prefs.edit().putString("name", name).putString("email", email)
            .putString("phone", phone).putString("password", hash(password)).apply()
    }

    fun checkLogin(email: String, password: String) =
        email.equals(prefs.getString("email", null), ignoreCase = true) &&
            hash(password) == prefs.getString("password", null)

    var photos: List<String>
        get() {
            val array = JSONArray(prefs.getString("photos", "[]"))
            return List(array.length()) { array.getString(it) }
        }
        set(value) = prefs.edit().putString("photos", JSONArray(value).toString()).apply()

    fun loadWorkouts(): MutableList<Workout> {
        val array = JSONArray(prefs.getString("workouts", "[]"))
        return MutableList(array.length()) { i ->
            val w = array.getJSONObject(i)
            val workout = Workout(w.getString("id"), w.getString("date"), w.getString("day"))
            val exercises = w.getJSONArray("exercises")
            for (j in 0 until exercises.length()) {
                val e = exercises.getJSONObject(j)
                val exercise = Exercise(e.getString("id"), e.getString("name"))
                val sets = e.getJSONArray("sets")
                for (k in 0 until sets.length()) {
                    val s = sets.getJSONObject(k)
                    exercise.sets.add(GymSet(s.getString("id"), s.getDouble("weight"), s.getInt("reps")))
                }
                workout.exercises.add(exercise)
            }
            workout
        }
    }

    fun saveWorkouts(workouts: List<Workout>) {
        val array = JSONArray()
        for (w in workouts) {
            val exercises = JSONArray()
            for (e in w.exercises) {
                val sets = JSONArray()
                for (s in e.sets) {
                    sets.put(JSONObject().put("id", s.id).put("weight", s.weight).put("reps", s.reps))
                }
                exercises.put(JSONObject().put("id", e.id).put("name", e.name).put("sets", sets))
            }
            array.put(JSONObject().put("id", w.id).put("date", w.date).put("day", w.day).put("exercises", exercises))
        }
        prefs.edit().putString("workouts", array.toString()).apply()
    }
}
