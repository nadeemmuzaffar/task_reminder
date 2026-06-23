package com.buddy.srs

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buddy.srs.activity.AddTaskActivity
import com.buddy.srs.activity.SettingActivity
import com.buddy.srs.adapter.TaskAdapter
import com.buddy.srs.data.Task
import com.buddy.srs.data.TaskDatabase
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    private lateinit var rvTasks: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var btnAddTask: FloatingActionButton
    private lateinit var etSearch: EditText
    private var taskList: List<Task> = listOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        window.statusBarColor = ContextCompat.getColor(this, R.color.teal_700)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.teal_700)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        initViews()
        setupRecyclerView()
        loadTasks()
        setupListeners()
    }
    private fun initViews() {
        rvTasks = findViewById(R.id.rvTasks)
        btnAddTask = findViewById(R.id.btnAddTask)
        etSearch = findViewById(R.id.etSearch)
        val icSetting = findViewById<ImageView>(R.id.ic_setting)
        icSetting.setOnClickListener {
            val intent = Intent(this, SettingActivity::class.java)
            startActivity(intent)
        }

    }
    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(this, taskList)
        rvTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }
    private fun loadTasks() {
        val db = TaskDatabase.getInstance(this)
        Thread {
            val tasks = db.taskDao().getAllTasks()

            runOnUiThread {
                taskList = tasks
                taskAdapter.updateList(tasks)
                if (tasks.isEmpty()) {
                    Toast.makeText(this, "No tasks available", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
    private fun setupListeners() {
        btnAddTask.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            startActivity(intent)
        }
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                val filteredList = taskList.filter {
                    it.title.lowercase().contains(query) || it.description.lowercase()
                        .contains(query)
                }
                taskAdapter.updateList(filteredList)
            }
        })
    }
        override fun onResume() {
        super.onResume()
        loadTasks()
    }

}
