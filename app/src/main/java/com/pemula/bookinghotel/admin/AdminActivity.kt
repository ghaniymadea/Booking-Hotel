package com.pemula.bookinghotel.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.pemula.bookinghotel.LoginActivity
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.fragment.FragmentBerandaAdmin
import com.pemula.bookinghotel.fragment.FragmentBooking
import com.pemula.bookinghotel.fragment.FragmentEditRoom
import com.pemula.bookinghotel.fragment.FragmentKamarAdmin

class AdminActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        bottomNav = findViewById(R.id.bottomNav)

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
                    replaceFragment(FragmentKamarAdmin())
                    true
                }
                R.id.nav_logout -> {
                    tampilkanDialogLogout()
                    true
                }
                else -> false
            }
        }
    }

    private fun tampilkanDialogLogout() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah kamu yakin ingin keluar?")
            .setPositiveButton("Ya, Keluar") { _, _ ->
                logout()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
                bottomNav.selectedItemId = R.id.nav_beranda
            }
            .setCancelable(false)
            .show()
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContainer, fragment)
            .commit()
    }

    private fun logout() {
        val session = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        session.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}