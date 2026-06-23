package com.buddy.srs.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.buddy.srs.R
import com.buddy.srs.data.Task
import com.buddy.srs.data.TaskDatabase
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var tvDesc: TextView
    private lateinit var tvDue: TextView
    private lateinit var tvPriority: TextView
    private lateinit var tvStatus: TextView

    private lateinit var btnShare: Button
    private lateinit var btnDelete: Button
    private lateinit var btnEdit: Button
    private var taskId: Int = -1
    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)
        window.statusBarColor = ContextCompat.getColor(this, R.color.teal_700)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.teal_700)
        tvTitle = findViewById(R.id.tvTitleDetail)
        tvDesc = findViewById(R.id.tvDescDetail)
        tvDue = findViewById(R.id.tvDueDetail)
        tvPriority = findViewById(R.id.tvPriorityDetail)
        tvStatus = findViewById(R.id.tvStatusDetail)

        btnShare = findViewById(R.id.btnShareWhatsapp)
        btnDelete = findViewById(R.id.btnDeleteTask)
        btnEdit = findViewById(R.id.btnEditTask)
        val icBack: ImageView = findViewById(R.id.ic_back)
        icBack.setOnClickListener {
            onBackPressed()
        }
        taskId = intent.getIntExtra("task_id", -1)
        if (taskId == -1) { Toast.makeText(this,"Invalid Task",Toast.LENGTH_SHORT).show(); finish() }
        loadTask()
        setupButtons()
    }
    private fun loadTask() {
        val db = TaskDatabase.getInstance(this)
        Thread {
            currentTask = db.taskDao().getTaskById(taskId)
            runOnUiThread {
                currentTask?.let { task ->
                    tvTitle.text = task.title
                    tvDesc.text = task.description
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    tvDue.text = dateFormat.format(Date(task.dueDateTime))
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val tvTime: TextView = findViewById(R.id.tvTime)
                    tvTime.text = timeFormat.format(Date(task.dueDateTime))
                    tvPriority.text = task.priority
                    tvStatus.text = task.status
                }
            }
        }.start()
    }

    private fun setupButtons() {
        btnShare.setOnClickListener {
            currentTask?.let { task ->
                val shareText = """
                    *Task Reminder*
                    Title: ${task.title}
                    Description: ${task.description}
                    Due: ${SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date(task.dueDateTime))}
                    Priority: ${task.priority}
                    Status: ${task.status}
                """.trimIndent()
                val intent = Intent(Intent.ACTION_VIEW)
                intent.data = Uri.parse("https://wa.me/?text=" + Uri.encode(shareText))
                startActivity(intent)
            }
        }

        btnDelete.setOnClickListener {
            val db = TaskDatabase.getInstance(this)
            Thread {
                currentTask?.let { db.taskDao().deleteTask(it) }
                runOnUiThread { Toast.makeText(this,"Task Deleted",Toast.LENGTH_SHORT).show(); finish() }
            }.start()
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            intent.putExtra("edit_task_id", taskId)
            startActivityForResult(intent, 100)
        }

    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadTask()
        }
    }

}
