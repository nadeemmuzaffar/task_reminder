package com.buddy.srs.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.buddy.srs.MainActivity
import com.buddy.srs.R

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        window.statusBarColor = ContextCompat.getColor(this, R.color.teal_700)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.teal_700)

        val prefs = getSharedPreferences("SRS_PREF", MODE_PRIVATE)
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        initView()

    }

    private fun initView() {
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etEmail = findViewById<EditText>(R.id.etEmail)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                etEmail.error = "Enter Email"
                return@setOnClickListener
            }
            val otp = "1234"
            val intent = Intent(this, EmailOTPActivity::class.java)
            intent.putExtra("email", email)
            intent.putExtra("otp", otp)
            startActivity(intent)
        }
    }
}