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

    private val roomPrices = mapOf(
        "Standar" to 200000,
        "Deluxe" to 350000,
        "Standar Double" to 250000,
        "Deluxe Double" to 400000
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_hotel)

        val namaHotel = intent.getStringExtra("NAMA_HOTEL") ?: "Hotel"
        val lokasi = intent.getStringExtra("LOKASI") ?: "-"
        val tanggalCheckin = intent.getStringExtra("TANGGAL") ?: ""
        val namaDrawable = intent.getStringExtra("DRAWABLE") ?: "hotel1"

        // ===================== VIEW =====================
        val imgHotel = findViewById<ImageView>(R.id.imgHotel)
        val tvNama = findViewById<TextView>(R.id.tvNamaHotel)
        val tvLokasi = findViewById<TextView>(R.id.tvLokasi)
        val tvHarga = findViewById<TextView>(R.id.tvHarga)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val tvTanggalCheckin = findViewById<TextView>(R.id.tvTanggalCheckin)
        val etHari = findViewById<EditText>(R.id.etHari)
        val btnPesan = findViewById<Button>(R.id.btnPesan)
        val spRoomType = findViewById<Spinner>(R.id.spRoomType)

        // ===================== DATA ROOM TYPE =====================
        val roomTypes = roomPrices.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roomTypes)
        spRoomType.adapter = adapter

        var selectedPrice = roomPrices["Standar"] ?: 0

        // ===================== SPINNER LISTENER =====================
        spRoomType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val selectedRoom = roomTypes[position]
                selectedPrice = roomPrices[selectedRoom] ?: 0

                tvHarga.text = formatRupiah(selectedPrice)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // ===================== DATA HOTEL =====================
        val resId = resources.getIdentifier(namaDrawable, "drawable", packageName)
        imgHotel.setImageResource(if (resId != 0) resId else R.drawable.hotel1)

        tvNama.text = namaHotel
        tvLokasi.text = lokasi
        tvHarga.text = formatRupiah(selectedPrice)

        tvTanggalCheckin.text = if (tanggalCheckin.isEmpty()) {
            tvTanggalCheckin.setTextColor(android.graphics.Color.parseColor("#FF9800"))
            "⚠️ Tanggal belum dipilih"
        } else {
            tvTanggalCheckin.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            "📅 Check-in: $tanggalCheckin"
        }

        // ===================== HITUNG TOTAL =====================
        etHari.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val hari = s.toString().toIntOrNull()

                if (hari != null && hari > 0) {
                    val total = hari * selectedPrice
                    tvTotal.text = "Total: ${formatRupiah(total)}"
                } else {
                    tvTotal.text = "Total: -"
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // ===================== PESAN =====================
        btnPesan.setOnClickListener {

            val hari = etHari.text.toString().toIntOrNull()

            if (hari == null || hari <= 0) {
                Toast.makeText(this, "Masukkan jumlah hari!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (tanggalCheckin.isEmpty()) {
                Toast.makeText(this, "Pilih tanggal check-in!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedRoom = spRoomType.selectedItem.toString()
            val total = hari * selectedPrice

            val sharedPref = getSharedPreferences("BOOKING", MODE_PRIVATE)
            val jsonArray = JSONArray(sharedPref.getString("data_booking", "[]"))

            val obj = JSONObject().apply {
                put("namaHotel", namaHotel)
                put("lokasi", lokasi)
                put("tanggal", tanggalCheckin)
                put("durasi", "$hari malam")
                put("tipeKamar", selectedRoom)   // ✅ TAMBAHAN PENTING
                put("total", formatRupiah(total))
                put("status", "Telah Dibooking")
                put("drawable", namaDrawable)
            }

            jsonArray.put(obj)

            sharedPref.edit()
                .putString("data_booking", jsonArray.toString())
                .apply()

            Toast.makeText(this, "Booking berhasil!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, BerandaActivity::class.java)
            intent.putExtra("BUKA_STATUS", true)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)

            finish()
        }
    }

    private fun formatRupiah(amount: Int): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp ${format.format(amount)}"
    }
}