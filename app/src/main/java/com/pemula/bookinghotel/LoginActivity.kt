package com.pemula.bookinghotel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Cek apakah sudah login — langsung ke Beranda tanpa perlu input lagi
        val sharedPref = getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        val sudahLogin = sharedPref.getBoolean("IS_LOGGED_IN", false)

        if (sudahLogin) {
            startActivity(Intent(this, BerandaActivity::class.java))
            finish()
            return // ✅ Hentikan onCreate agar tidak lanjut render layout login
        }

        setContentView(R.layout.activity_login)

        val etName     = findViewById<EditText>(R.id.etName)
        val etEmail    = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin   = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        btnLogin.setOnClickListener {
            val name     = etName.text.toString().trim()
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Isi semua field!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userData    = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
            val savedName   = userData.getString("NAME",     "")
            val savedEmail  = userData.getString("EMAIL",    "")
            val savedPass   = userData.getString("PASSWORD", "")

            if (name == savedName && email == savedEmail && password == savedPass) {

                // ✅ Simpan status login
                sharedPref.edit()
                    .putBoolean("IS_LOGGED_IN", true)
                    .putString("NAMA_LOGIN", name)  // simpan nama untuk ditampilkan di profil
                    .apply()

                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this, BerandaActivity::class.java))
                finish()

            } else {
                Toast.makeText(this, "Data tidak cocok!", Toast.LENGTH_SHORT).show()
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}