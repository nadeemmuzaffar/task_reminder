package com.buddy.srs.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.buddy.srs.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SyncNowActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sync_now)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        Toast.makeText(this, "Sync started...", Toast.LENGTH_SHORT).show()
        progressBar.isIndeterminate = true
        Handler(Looper.getMainLooper()).postDelayed({
            val currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            val prefs = getSharedPreferences("sync_prefs", MODE_PRIVATE)
            prefs.edit().putString("last_sync_time", currentTime).apply()
            Toast.makeText(this, "Sync Completed!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SettingActivity::class.java))
            finish()
        }, 5000)
    }
}
