package com.buddy.srs.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.buddy.srs.MainActivity
import com.buddy.srs.R

class EmailOTPActivity : AppCompatActivity() {

    private lateinit var otp1: EditText
    private lateinit var otp2: EditText
    private lateinit var otp3: EditText
    private lateinit var otp4: EditText
    private lateinit var btnContinue: Button
    private lateinit var tvResend: TextView
    private lateinit var tvTimer: TextView

    private var receivedOtp: String = ""
    private var email: String = ""
    private var timeLeft = 60
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_email_otpactivity)
        receivedOtp = intent.getStringExtra("otp") ?: "1234"
        email = intent.getStringExtra("email") ?: ""
        initViews()
        setupOtpAutoMove()
        startTimer()

        btnContinue.setOnClickListener { verifyOtp() }
        tvResend.setOnClickListener { resendOtp() }
    }

    private fun initViews() {
        otp1 = findViewById(R.id.otp1)
        otp2 = findViewById(R.id.otp2)
        otp3 = findViewById(R.id.otp3)
        otp4 = findViewById(R.id.otp4)
        btnContinue = findViewById(R.id.btnContinue)
        tvResend = findViewById(R.id.tvResend)
        tvTimer = findViewById(R.id.tvTimer)
    }

    private fun setupOtpAutoMove() {
        otp1.addTextChangedListener(SimpleWatcher { if (it.length == 1) otp2.requestFocus() })
        otp2.addTextChangedListener(SimpleWatcher { if (it.length == 1) otp3.requestFocus() })
        otp3.addTextChangedListener(SimpleWatcher { if (it.length == 1) otp4.requestFocus() })
        otp4.addTextChangedListener(SimpleWatcher {})
    }

    private fun verifyOtp() {
        val userOtp =
            otp1.text.toString() +
                    otp2.text.toString() +
                    otp3.text.toString() +
                    otp4.text.toString()

        if (userOtp == receivedOtp) {
            val prefs = getSharedPreferences("SRS_PREF", MODE_PRIVATE)
            prefs.edit().putBoolean("isLoggedIn", true).apply()
            Toast.makeText(this, "OTP Verified!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, SettingActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Invalid OTP!", Toast.LENGTH_SHORT).show()
        }
    }
    private fun startTimer() {
        handler.post(object : Runnable {
            override fun run() {
                if (timeLeft > 0) {
                    timeLeft--
                    tvTimer.text = "00:${String.format("%02d", timeLeft)}"
                    handler.postDelayed(this, 1000)
                }
            }
        })
    }
    private fun resendOtp() {
        Toast.makeText(this, "OTP is always 1234", Toast.LENGTH_SHORT).show()
        timeLeft = 60
        startTimer()
    }
    class SimpleWatcher(val callback: (String) -> Unit) : TextWatcher {
        override fun afterTextChanged(s: Editable?) { callback(s.toString()) }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }
}
