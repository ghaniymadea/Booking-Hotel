package com.pemula.bookinghotel

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.pemula.bookinghotel.fragment.FragmentBeranda
import com.pemula.bookinghotel.fragment.FragmentProfile
import com.pemula.bookinghotel.fragment.FragmentStatus

class BerandaActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_beranda)

        bottomNav = findViewById(R.id.bottomNav)

        // 🔥 Listener pindah fragment
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    loadFragment(FragmentBeranda())
                    true
                }
                R.id.nav_status -> {
                    loadFragment(FragmentStatus())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(FragmentProfile())
                    true
                }
                else -> false
            }
        }

        // 🔥 Default fragment
        if (savedInstanceState == null) {
            val bukaStatus = intent.getBooleanExtra("BUKA_STATUS", false)

            if (bukaStatus) {
                loadFragment(FragmentStatus())
                bottomNav.selectedItemId = R.id.nav_status
            } else {
                loadFragment(FragmentBeranda())
                bottomNav.selectedItemId = R.id.nav_beranda
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameLayout, fragment)
            .commit()
    }
}