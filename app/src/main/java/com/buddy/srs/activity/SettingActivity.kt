package com.buddy.srs.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.buddy.srs.MainActivity
import com.buddy.srs.R

class SettingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_setting)
        initiView()
    }
    private fun initiView() {
        val tv_accountInfo = findViewById<LinearLayout>(R.id.ac_Linear)
        val tvLastSync = findViewById<TextView>(R.id.tv_lastTimeSync)
        logoutView()
        val prefs = getSharedPreferences("sync_prefs", MODE_PRIVATE)
        val lastSyncTime = prefs.getString("last_sync_time", "Please Syncing")
        if (lastSyncTime != null) {
            tvLastSync.text = "Last sync: $lastSyncTime"
            tvLastSync.setTextColor(resources.getColor(android.R.color.holo_green_dark))
        } else {
            tvLastSync.text = "Last sync: No sync yet"
        }
        tvLastSync.text = "Last sync: $lastSyncTime"
        tv_accountInfo.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
        val ic_sync = findViewById<LinearLayout>(R.id.linear_sync)
        ic_sync.setOnClickListener {
            val intent = Intent(this, SyncNowActivity::class.java)
            startActivity(intent)
        }
    }
    private fun logoutView() {
        val icLogout = findViewById<LinearLayout>(R.id.logoutLinear)
        icLogout.setOnClickListener {
            val prefs = getSharedPreferences("SRS_PREF", MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}