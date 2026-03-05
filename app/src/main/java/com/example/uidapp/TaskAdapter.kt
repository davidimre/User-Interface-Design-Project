package com.example.uidapp


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val taskList: List<Task>,
    private val onTaskChecked: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val taskIcon: ImageView = view.findViewById(R.id.taskIcon)
        val taskTitle: TextView = view.findViewById(R.id.taskTitle)
        val taskTime: TextView = view.findViewById(R.id.taskTime)
        val taskCheckbox: CheckBox = view.findViewById(R.id.taskCheckbox)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task_card, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        holder.taskTitle.text = task.title
        holder.taskTime.text = task.time
        holder.taskCheckbox.isChecked = task.isCompleted

        holder.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked
            onTaskChecked(task)
        }
    }


    override fun getItemCount(): Int {
        return taskList.size
    }
}

