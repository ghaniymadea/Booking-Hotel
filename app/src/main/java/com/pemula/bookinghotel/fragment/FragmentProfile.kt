package com.pemula.bookinghotel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

class FragmentProfile : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // ✅ Ambil data dari dua SharedPreferences
        val session  = requireActivity().getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        val userData = requireActivity().getSharedPreferences("USER_DATA",    Context.MODE_PRIVATE)

        val namaLogin = session.getString("NAMA_LOGIN", "Pengguna") ?: "Pengguna"
        val email     = userData.getString("EMAIL",     "-")        ?: "-"

        // ✅ Isi semua TextView profil
        view.findViewById<TextView>(R.id.tvNamaProfil)?.text  = namaLogin
        view.findViewById<TextView>(R.id.tvNameDetail)?.text  = namaLogin
        view.findViewById<TextView>(R.id.tvEmail)?.text       = email
        view.findViewById<TextView>(R.id.tvEmailDetail)?.text = email

        // ✅ Tombol logout dengan konfirmasi dialog
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)
        btnLogout?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Logout") { _, _ ->

                    // ✅ Hapus sesi login saja, data USER_DATA tetap tersimpan
                    session.edit()
                        .putBoolean("IS_LOGGED_IN", false)
                        .remove("NAMA_LOGIN")
                        .apply()

                    Toast.makeText(requireContext(), "Berhasil logout 👋", Toast.LENGTH_SHORT).show()

                    // ✅ Kembali ke LoginActivity, bersihkan semua back stack
                    Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(this)
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        return view
    }
}