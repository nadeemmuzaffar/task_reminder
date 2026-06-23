package com.buddy.srs.activity

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.buddy.srs.R
import com.buddy.srs.data.Task
import android.provider.Settings
import android.view.Gravity
import com.buddy.srs.data.TaskDatabase
import com.buddy.srs.utils.NotificationHelper
import java.text.SimpleDateFormat
import java.util.*

class AddTaskActivity : AppCompatActivity() {
    private lateinit var etTitle: EditText
    private lateinit var etDesc: EditText
    private lateinit var tvDate: TextView
    private lateinit var tvTime: TextView
    private lateinit var spinnerPriority: Spinner
    private lateinit var spinnerStatus: Spinner
    private lateinit var btnSave: Button
    private val calendar = Calendar.getInstance()
    private var editTaskId: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)
        window.statusBarColor = ContextCompat.getColor(this, R.color.teal_700)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.teal_700)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }
        initViews()
        setupSpinners()
        setupDatePicker()
        setupTimePicker()
        editTaskId = intent.getIntExtra("edit_task_id", -1)
        if (editTaskId != -1) {
            loadTaskForEdit(editTaskId)
        }
        setupSaveButton()
    }
    private fun initViews() {
        etTitle = findViewById(R.id.etTitle)
        etDesc = findViewById(R.id.etDescription)
        tvDate = findViewById(R.id.tvDueDate)
        tvTime = findViewById(R.id.tvDueTime)
        spinnerPriority = findViewById(R.id.spinnerPriority)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        btnSave = findViewById(R.id.btnSaveTask)

        val icBack: ImageView = findViewById(R.id.ic_back)
        icBack.setOnClickListener { onBackPressed() }
    }
    private fun setupSpinners() {
        val priorities = listOf("Priority", "Status")
        val priorityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPriority.adapter = priorityAdapter
        val statuses = listOf("Pending", "Completed")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statuses)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = statusAdapter
    }
    private fun setupDatePicker() {
        tvDate.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            DatePickerDialog(this, { _, y, m, d ->
                calendar.set(y, m, d)
                tvDate.text = "$d-${m + 1}-$y"
            }, year, month, day).show()
        }
    }
    private fun setupTimePicker() {
        tvTime.setOnClickListener {
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)
            TimePickerDialog(this, { _, h, m ->
                calendar.set(Calendar.HOUR_OF_DAY, h)
                calendar.set(Calendar.MINUTE, m)
                tvTime.text = String.format("%02d:%02d", h, m)
            }, hour, minute, false).show()
        }
    }
    private fun loadTaskForEdit(taskId: Int) {
        val db = TaskDatabase.getInstance(this)
        Thread {
            val task = db.taskDao().getTaskById(taskId)
            runOnUiThread {
                if (task != null) {
                    etTitle.setText(task.title)
                    etDesc.setText(task.description)

                    calendar.timeInMillis = task.dueDateTime

                    tvDate.text = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                        .format(Date(task.dueDateTime))

                    tvTime.text = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        .format(Date(task.dueDateTime))
                    spinnerPriority.setSelection(
                        (spinnerPriority.adapter as ArrayAdapter<String>)
                            .getPosition(task.priority)
                    )
                    spinnerStatus.setSelection(
                        (spinnerStatus.adapter as ArrayAdapter<String>)
                            .getPosition(task.status)
                    )
                    btnSave.text = "Update Task"
                }
            }
        }.start()
    }
    private fun setupSaveButton() {
        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val priority = spinnerPriority.selectedItem.toString()
            val status = spinnerStatus.selectedItem.toString()

            if (title.isEmpty()) {
                etTitle.error = "Title required"
                return@setOnClickListener
            }

            if (tvDate.text.isEmpty() || tvTime.text.isEmpty()) {
                Toast.makeText(this, "Select date & time", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dueDateTimeMillis = calendar.timeInMillis
            val db = TaskDatabase.getInstance(this)

            Thread {
                if (editTaskId != -1) {
                    val updatedTask = Task(
                        id = editTaskId,
                        title = title,
                        description = desc,
                        dueDateTime = dueDateTimeMillis,
                        priority = priority,
                        status = status,
                        createdAt = System.currentTimeMillis()
                    )
                    db.taskDao().updateTask(updatedTask)
                    NotificationHelper.scheduleNotification(this, updatedTask)

                } else {
                    val newTask = Task(
                        id = 0,
                        title = title,
                        description = desc,
                        dueDateTime = dueDateTimeMillis,
                        priority = priority,
                        status = status,
                        createdAt = System.currentTimeMillis()
                    )
                    db.taskDao().insertTask(newTask)
                    NotificationHelper.scheduleNotification(this, newTask)
                }
                runOnUiThread {
                    val inflater = layoutInflater
                    val view = inflater.inflate(R.layout.custom_toast, null)
                    val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
                    tvMessage.text = "Task Saved"
                    val toast = Toast(this)
                    toast.duration = Toast.LENGTH_SHORT
                    toast.view = view
                    toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 150)
                    toast.show()
                    finish()
                }

            }.start()
        }
    }
}
