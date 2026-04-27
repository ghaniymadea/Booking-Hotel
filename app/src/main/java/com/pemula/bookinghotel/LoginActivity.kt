package com.pemula.bookinghotel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pemula.bookinghotel.admin.AdminActivity
import com.pemula.bookinghotel.controler.AuthControllers
import com.pemula.bookinghotel.model.Login
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Cek session — langsung masuk kalau sudah login
        val session = getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        val sudahLogin = session.getBoolean("IS_LOGGED_IN", false)

        if (sudahLogin) {
            val roleId = session.getInt("ROLE_ID", 2)
            if (roleId == 1) {
                startActivity(Intent(this, AdminActivity::class.java))
            } else {
                startActivity(Intent(this, BerandaActivity::class.java))
            }
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val controllers = AuthControllers()
        val etEmail    = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPassword)
        val btnLogin   = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        btnLogin.setOnClickListener {
            val email_xml    = etEmail.text?.toString().orEmpty()
            val password_xml = etPassword.text?.toString().orEmpty()

            if (email_xml.isEmpty() || password_xml.isEmpty()) {
                Toast.makeText(this, "Isi semua field!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val loginData = Login(Email = email_xml, Password = password_xml)
                val respons = controllers.loginController(loginData)

                if (respons != null) {
                    // 🔥 Simpan session setelah login berhasil
                    session.edit()
                        .putBoolean("IS_LOGGED_IN", true)
                        .putInt("USER_ID", respons.Id)
                        .putString("NAMA_LOGIN", respons.Name)
                        .putString("EMAIL", respons.Email)
                        .putInt("ROLE_ID", respons.RoleId)
                        .apply()

                    if (respons.RoleId == 1) {
                        // 🔥 Admin
                        startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                    } else {
                        // 🔥 Customer
                        startActivity(Intent(this@LoginActivity, BerandaActivity::class.java))
                    }
                    finish()

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Email atau Password salah!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}