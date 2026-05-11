package com.pemula.bookinghotel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Tampilkan splash selama 2 detik lalu arahkan ke halaman berikutnya
        Handler(Looper.getMainLooper()).postDelayed({

            val sharedPref = getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
            val sudahLogin = sharedPref.getBoolean("IS_LOGGED_IN", false)

            val nextActivity = if (sudahLogin) {
                Intent(this, BerandaActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }

            startActivity(nextActivity)
            finish()

        }, 2000) // 2000ms = 2 detik
    }
}