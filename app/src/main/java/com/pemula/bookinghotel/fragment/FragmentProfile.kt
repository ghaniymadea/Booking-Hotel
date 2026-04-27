package com.pemula.bookinghotel.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.pemula.bookinghotel.LoginActivity
import com.pemula.bookinghotel.R

class FragmentProfile : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        val session = requireActivity().getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)

        val nama  = session.getString("NAMA_LOGIN", "Pengguna") ?: "Pengguna"
        val email = session.getString("EMAIL", "-") ?: "-"

        // 🔥 Tampilkan data
        view.findViewById<TextView>(R.id.tvNamaProfil)?.text  = nama
        view.findViewById<TextView>(R.id.tvNameDetail)?.text  = nama
        view.findViewById<TextView>(R.id.tvEmail)?.text       = email
        view.findViewById<TextView>(R.id.tvEmailDetail)?.text = email

        // 🔥 Logout
        view.findViewById<Button>(R.id.btnLogout)?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Logout") { _, _ ->
                    session.edit().clear().apply()
                    Toast.makeText(requireContext(), "Berhasil logout", Toast.LENGTH_SHORT).show()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        return view
    }
}