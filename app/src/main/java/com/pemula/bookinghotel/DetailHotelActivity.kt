package com.pemula.bookinghotel

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.*

class DetailHotelActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_hotel)

        // ✅ Ambil semua data dari Intent
        val namaHotel      = intent.getStringExtra("NAMA_HOTEL") ?: "Hotel"
        val lokasi         = intent.getStringExtra("LOKASI")     ?: "-"
        val hargaText      = intent.getStringExtra("HARGA")      ?: "0"
        val tanggalCheckin = intent.getStringExtra("TANGGAL")    ?: ""
        val namaDrawable   = intent.getStringExtra("DRAWABLE")   ?: "hotel1"

        val hargaPerMalam  = hargaText.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0

        // ✅ Bind semua view
        val imgHotel         = findViewById<ImageView>(R.id.imgHotel)
        val tvNama           = findViewById<TextView>(R.id.tvNamaHotel)
        val tvLokasi         = findViewById<TextView>(R.id.tvLokasi)
        val tvHarga          = findViewById<TextView>(R.id.tvHarga)
        val tvTotal          = findViewById<TextView>(R.id.tvTotal)
        val tvTanggalCheckin = findViewById<TextView>(R.id.tvTanggalCheckin)
        val etHari           = findViewById<EditText>(R.id.etHari)
        val btnPesan         = findViewById<Button>(R.id.btnPesan)

        // ✅ Set gambar sesuai hotel yang diklik
        val resId = resources.getIdentifier(namaDrawable, "drawable", packageName)
        imgHotel.setImageResource(if (resId != 0) resId else R.drawable.hotel1)

        // ✅ Set teks
        tvNama.text   = namaHotel
        tvLokasi.text = lokasi
        tvHarga.text  = hargaText

        // ✅ Tampilkan status tanggal check-in
        if (tanggalCheckin.isEmpty()) {
            tvTanggalCheckin.text = "⚠️ Tanggal belum dipilih"
            tvTanggalCheckin.setTextColor(android.graphics.Color.parseColor("#FF9800"))
        } else {
            tvTanggalCheckin.text = "📅 Check-in: $tanggalCheckin"
            tvTanggalCheckin.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        }

        // ✅ Hitung total otomatis saat mengetik jumlah hari
        etHari.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val hari  = s.toString().toIntOrNull() ?: 0
                val total = hari * hargaPerMalam
                tvTotal.text = if (hari > 0) "Total: ${formatRupiah(total)}" else "Total: -"
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnPesan.setOnClickListener {
            val hariText = etHari.text.toString().trim()

            if (hariText.isEmpty()) {
                Toast.makeText(this, "Masukkan jumlah hari!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val hari = hariText.toIntOrNull()
            if (hari == null || hari <= 0) {
                Toast.makeText(this, "Jumlah hari tidak valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (tanggalCheckin.isEmpty()) {
                Toast.makeText(this, "⚠️ Kamu belum memilih tanggal check-in!", Toast.LENGTH_SHORT).show()
            }

            val total = hargaPerMalam * hari

            // ✅ Simpan ke SharedPreferences — termasuk drawable untuk ditampilkan di status
            val sharedPref = getSharedPreferences("BOOKING", MODE_PRIVATE)
            val jsonArray  = JSONArray(sharedPref.getString("data_booking", "[]"))

            val obj = JSONObject().apply {
                put("namaHotel", namaHotel)
                put("lokasi",    lokasi)
                put("tanggal",   tanggalCheckin.ifEmpty { "-" })
                put("durasi",    "$hari malam")
                put("total",     formatRupiah(total))
                put("status",    "Telah Dibooking")
                put("drawable",  namaDrawable) // ✅ Simpan juga untuk keperluan di halaman status
            }
            jsonArray.put(obj)

            sharedPref.edit()
                .putString("data_booking", jsonArray.toString())
                .apply()

            Toast.makeText(this, "Booking berhasil! 🎉", Toast.LENGTH_SHORT).show()

            Intent(this, BerandaActivity::class.java).apply {
                putExtra("BUKA_STATUS", true)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(this)
            }
            finish()
        }
    }

    private fun formatRupiah(amount: Int): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp ${format.format(amount)}"
    }
}