package com.example.gymlog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class SetRow(val exercise: Exercise, val set: GymSet, val number: Int)

class SetAdapter(
    private val onEdit: (SetRow) -> Unit,
    private val onDelete: (SetRow) -> Unit
) : RecyclerView.Adapter<SetAdapter.Holder>() {

    private var rows = listOf<SetRow>()

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.tvSet)
        val delete: Button = view.findViewById(R.id.btnDelete)
    }

    fun submit(workout: Workout?) {
        rows = workout?.exercises.orEmpty().flatMap { e ->
            e.sets.mapIndexed { i, s -> SetRow(e, s, i + 1) }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_set, parent, false))

    override fun getItemCount() = rows.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val row = rows[position]
        holder.text.text = "${row.exercise.name}\nSet ${row.number}: ${row.set.weight} kg x ${row.set.reps}"
        holder.itemView.setOnClickListener { onEdit(row) }
        holder.delete.setOnClickListener { onDelete(row) }
    }
}
