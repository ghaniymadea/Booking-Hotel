package com.pemula.bookinghotel.fragment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.*
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.pemula.bookinghotel.LoginActivity
import com.pemula.bookinghotel.R
import java.io.File
import java.io.FileOutputStream

class FragmentProfile : Fragment() {

    companion object {
        private const val REQUEST_IMAGE_GALLERY = 101
        private const val REQUEST_IMAGE_CAMERA  = 102
    }

    private lateinit var imgProfile: ImageView
    private lateinit var tvNamaProfil: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvNameDetail: TextView
    private lateinit var tvEmailDetail: TextView
    private lateinit var session: android.content.SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        session = requireActivity().getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)

        // ── Bind semua view sesuai ID layout asli ──
        imgProfile    = view.findViewById(R.id.imgProfile)
        tvNamaProfil  = view.findViewById(R.id.tvNamaProfil)
        tvEmail       = view.findViewById(R.id.tvEmail)
        tvNameDetail  = view.findViewById(R.id.tvNameDetail)
        tvEmailDetail = view.findViewById(R.id.tvEmailDetail)

        // ── Ambil data dari SharedPreferences ──
        val nama    = session.getString("NAMA_LOGIN", "Pengguna") ?: "Pengguna"
        val email   = session.getString("EMAIL", "-")             ?: "-"
        val fotoUri = session.getString("FOTO_PROFIL", null)

        // ── Tampilkan data teks ──
        updateTampilan(nama, email)

        // ── Tampilkan foto jika sudah disimpan sebelumnya ──
        if (!fotoUri.isNullOrEmpty()) {
            tampilkanFoto(Uri.parse(fotoUri))
        }

        // ── Tombol Ganti Foto ──
        view.findViewById<Button>(R.id.btnGantiFoto).setOnClickListener {
            showImagePickerDialog()
        }

        // ── Tombol Edit Profil ──
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnEdit)
            .setOnClickListener {
                showEditProfileDialog(
                    session.getString("NAMA_LOGIN", "Pengguna") ?: "Pengguna",
                    session.getString("EMAIL", "-") ?: "-"
                )
            }

        // ── Tombol Logout ──
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnLogout)
            .setOnClickListener {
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

    // ─────────────────────────────────────────────
    // Update semua TextView sekaligus
    // ─────────────────────────────────────────────
    private fun updateTampilan(nama: String, email: String) {
        tvNamaProfil.text  = nama
        tvEmail.text       = email
        tvNameDetail.text  = nama
        tvEmailDetail.text = email
    }

    // ─────────────────────────────────────────────
    // Tampilkan foto dengan Glide (lingkaran)
    // ─────────────────────────────────────────────
    private fun tampilkanFoto(uri: Uri) {
        Glide.with(this)
            .load(uri)
            .circleCrop()
            .placeholder(android.R.drawable.ic_menu_myplaces)
            .into(imgProfile)
    }

    // ─────────────────────────────────────────────
    // Dialog pilih sumber foto
    // ─────────────────────────────────────────────
    private fun showImagePickerDialog() {
        val pilihan = arrayOf("📷  Ambil dari Kamera", "🖼️  Pilih dari Galeri")
        AlertDialog.Builder(requireContext())
            .setTitle("Ganti Foto Profil")
            .setItems(pilihan) { _, which ->
                when (which) {
                    0 -> bukaKamera()
                    1 -> bukaGaleri()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun bukaGaleri() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_IMAGE_GALLERY)
    }

    private fun bukaKamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_IMAGE_CAMERA)
    }

    // ─────────────────────────────────────────────
    // Terima hasil foto
    // ─────────────────────────────────────────────
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_IMAGE_GALLERY -> {
                val uri = data?.data ?: return
                simpanUriFoto(uri)
                tampilkanFoto(uri)
                Toast.makeText(requireContext(), "Foto profil diperbarui ✅", Toast.LENGTH_SHORT).show()
            }
            REQUEST_IMAGE_CAMERA -> {
                @Suppress("DEPRECATION")
                val bitmap = data?.extras?.get("data") as? Bitmap ?: return
                val uri = simpanBitmapKeFile(bitmap) ?: return
                simpanUriFoto(uri)
                tampilkanFoto(uri)
                Toast.makeText(requireContext(), "Foto profil diperbarui ✅", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun simpanUriFoto(uri: Uri) {
        session.edit().putString("FOTO_PROFIL", uri.toString()).apply()
    }

    // Simpan bitmap kamera ke file internal → kembalikan URI via FileProvider
    private fun simpanBitmapKeFile(bitmap: Bitmap): Uri? {
        return try {
            val file = File(requireContext().filesDir, "foto_profil.jpg")
            val out  = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            out.flush(); out.close()
            androidx.core.content.FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ─────────────────────────────────────────────
    // Dialog Edit Profil — Nama & Email
    // ─────────────────────────────────────────────
    private fun showEditProfileDialog(currentNama: String, currentEmail: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_profile, null)

        val etNama  = dialogView.findViewById<EditText>(R.id.etEditNama)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEditEmail)

        // Isi dengan nilai saat ini
        etNama.setText(currentNama)
        etEmail.setText(currentEmail)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profil")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val newNama  = etNama.text.toString().trim()
                val newEmail = etEmail.text.toString().trim()

                if (newNama.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Simpan ke SharedPreferences
                session.edit()
                    .putString("NAMA_LOGIN", newNama)
                    .putString("EMAIL", newEmail)
                    .apply()

                // Langsung update tampilan tanpa reload
                updateTampilan(newNama, newEmail)
                Toast.makeText(requireContext(), "Profil berhasil diperbarui ✅", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}