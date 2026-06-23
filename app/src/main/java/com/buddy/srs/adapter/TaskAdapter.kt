package com.buddy.srs.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buddy.srs.R
import com.buddy.srs.activity.TaskDetailActivity
import com.buddy.srs.data.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val context: Context,
    private var taskList: List<Task>
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.itemTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.itemDescription)
        val tvDue: TextView = itemView.findViewById(R.id.itemDate)
        val tvStatus: TextView = itemView.findViewById(R.id.itemStatus)
        val ivShare: ImageView = itemView.findViewById(R.id.ic_share)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description

        val sdf = SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault())
        val formattedTime = sdf.format(Date(task.dueDateTime))

        holder.tvDue.text = "Due: $formattedTime"
        holder.tvStatus.text = task.status

        when (task.status.lowercase()) {
            "completed" -> holder.tvStatus.setTextColor(context.getColor(R.color.green))
            "pending" -> holder.tvStatus.setTextColor(context.getColor(R.color.orange))
            "overdue" -> holder.tvStatus.setTextColor(context.getColor(R.color.red))
            else -> holder.tvStatus.setTextColor(context.getColor(R.color.black))
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, TaskDetailActivity::class.java)
            intent.putExtra("task_id", task.id)
            context.startActivity(intent)
        }

        holder.ivShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Task: ${task.title}\nDescription: ${task.description}\nDue: $formattedTime\nStatus: ${task.status}"
            )
            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
        }
    }
    override fun getItemCount(): Int = taskList.size
    fun updateList(newList: List<Task>) {
        taskList = newList
        notifyDataSetChanged()
    }
}
