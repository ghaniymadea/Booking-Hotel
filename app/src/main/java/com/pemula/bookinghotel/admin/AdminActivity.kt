package com.pemula.bookinghotel.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.pemula.bookinghotel.LoginActivity
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.fragment.FragmentBerandaAdmin
import com.pemula.bookinghotel.fragment.FragmentBooking
import com.pemula.bookinghotel.fragment.FragmentKamar

class AdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // 🔥 Default fragment (Beranda)
        replaceFragment(FragmentBerandaAdmin())

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_beranda -> {
                    replaceFragment(FragmentBerandaAdmin())
                    true
                }
                R.id.nav_booking -> {
                    replaceFragment(FragmentBooking())
                    true
                }
                R.id.nav_kamar -> {
                    replaceFragment(FragmentKamar())
                    true
                }
                R.id.nav_logout -> {
                    logout()
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContainer, fragment)
            .commit()
    }

    private fun logout() {
        // 🔥 Hapus session
        val session = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        session.edit().clear().apply()

        // 🔥 Pindah ke login dan hapus back stack
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}