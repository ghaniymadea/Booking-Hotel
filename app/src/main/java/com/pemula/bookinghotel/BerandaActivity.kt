package com.pemula.bookinghotel

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.pemula.bookinghotel.fragment.FragmentStatus
import java.util.*

class BerandaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_beranda)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // 🔥 HANDLE NAVBAR
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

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

        // 🔥 CEK: HABIS BOOKING?
        val bukaStatus = intent.getBooleanExtra("BUKA_STATUS", false)

        if (bukaStatus) {
            bottomNav.selectedItemId = R.id.nav_status
            loadFragment(FragmentStatus())
        } else {
            // 🔥 DEFAULT (HANYA JIKA BUKAN DARI BOOKING)
            bottomNav.selectedItemId = R.id.nav_beranda
            loadFragment(FragmentBeranda())
        }

        // 🔍 SEARCH
        val etSearch = findViewById<EditText?>(R.id.etSearch)

        etSearch?.setOnEditorActionListener { _, _, _ ->
            val keyword = etSearch.text.toString()
            Toast.makeText(this, "Cari: $keyword", Toast.LENGTH_SHORT).show()
            true
        }

        // 📍 PILIH KOTA
        val tvCity = findViewById<TextView?>(R.id.tvCity)

        tvCity?.setOnClickListener {
            val cities = arrayOf("Jakarta", "Padang", "Bukittinggi", "Bandung")

            AlertDialog.Builder(this)
                .setTitle("Pilih Kota")
                .setItems(cities) { _, which ->
                    tvCity.text = cities[which]
                }
                .show()
        }

        // 📅 PILIH TANGGAL
        val tvDate = findViewById<TextView?>(R.id.tvDate)

        tvDate?.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val tanggal = "$day/${month + 1}/$year"
                    tvDate.text = tanggal
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // 🔥 CLICK HOTEL
        val card1 = findViewById<CardView?>(R.id.cardHotel1)
        val card2 = findViewById<CardView?>(R.id.cardHotel2)
        val card3 = findViewById<CardView?>(R.id.cardHotel3)

        card1?.setOnClickListener {
            bukaDetail("Hotel Grand Indonesia", "Jakarta • ⭐ 4.5", "Rp 450.000 / malam")
        }

        card2?.setOnClickListener {
            bukaDetail("Hotel Padang Indah", "Padang • ⭐ 4.3", "Rp 350.000 / malam")
        }

        card3?.setOnClickListener {
            bukaDetail("Hotel Bukittinggi View", "Bukittinggi • ⭐ 4.6", "Rp 500.000 / malam")
        }
    }

    // 🔥 PINDAH FRAGMENT
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameLayout, fragment)
            .commit()
    }

    // 🔥 KE DETAIL
    private fun bukaDetail(nama: String, lokasi: String, harga: String) {
        val intent = Intent(this, DetailHotelActivity::class.java)
        intent.putExtra("NAMA_HOTEL", nama)
        intent.putExtra("LOKASI", lokasi)
        intent.putExtra("HARGA", harga)
        startActivity(intent)
    }
}