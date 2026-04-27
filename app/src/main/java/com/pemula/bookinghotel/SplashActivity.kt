package com.pemula.bookinghotel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        val sudahLogin = sharedPref.getBoolean("IS_LOGGED_IN", false)

        // langsung arahkan setelah splash
        val nextActivity = if (sudahLogin) {
            Intent(this, BerandaActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }

        startActivity(nextActivity)
        finish()
    }
}