package com.pemula.bookinghotel

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import java.util.*

class FragmentBeranda : Fragment() {

    // ✅ Tambah field drawable untuk kirim gambar ke DetailHotelActivity
    data class Hotel(
        val nama: String,
        val kota: String,
        val lokasi: String,
        val harga: String,
        val drawable: String
    )

    private val hotelList = listOf(
        Hotel("Hotel Grand Indonesia", "Jakarta",     "Jakarta • ⭐ 4.5",     "Rp 450.000 / malam", "hotel1"),
        Hotel("Hotel Padang Indah",    "Padang",      "Padang • ⭐ 4.3",      "Rp 350.000 / malam", "hotel2"),
        Hotel("Hotel Bukittinggi View","Bukittinggi", "Bukittinggi • ⭐ 4.6",  "Rp 500.000 / malam", "hotel3")
    )

    private val cities = arrayOf(
        "Semua Kota", "Jakarta", "Padang", "Bukittinggi", "Bandung", "Medan", "Surabaya"
    )

    private var filterKota    = "Semua Kota"
    private var filterTanggal = ""
    private var filterKeyword = ""

    private data class CardItem(val card: CardView, val hotel: Hotel)
    private val cardItems = mutableListOf<CardItem>()

    private lateinit var tvEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_beranda, container, false)

        tvEmpty = view.findViewById(R.id.tvEmpty)

        // ✅ Urutan: card dulu baru filter, agar cardItems sudah terisi saat applyFilter()
        setupHotelCards(view)
        setupSearch(view)
        setupCityPicker(view)
        setupDatePicker(view)

        return view
    }

    // 🔍 SEARCH
    private fun setupSearch(view: View) {
        val etSearch = view.findViewById<EditText>(R.id.etSearch)

        // ✅ Pakai import yang benar, bukan android.text.TextWatcher inline
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterKeyword = s.toString().trim().lowercase()
                applyFilter()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                filterKeyword = etSearch.text.toString().trim().lowercase()
                applyFilter()
                true
            } else false
        }
    }

    // 📍 PILIH KOTA
    private fun setupCityPicker(view: View) {
        val tvCity = view.findViewById<TextView>(R.id.tvCity)

        tvCity.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Pilih Kota")
                .setItems(cities) { _, which ->
                    filterKota = cities[which]
                    tvCity.text = if (filterKota == "Semua Kota") "Pilih Kota" else filterKota
                    applyFilter()
                }
                .show()
        }
    }

    // 📅 PILIH TANGGAL
    private fun setupDatePicker(view: View) {
        val tvDate = view.findViewById<TextView>(R.id.tvDate)

        tvDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            val picker = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    filterTanggal = String.format("%02d/%02d/%04d", day, month + 1, year)
                    tvDate.text   = "📅 $filterTanggal"
                    Toast.makeText(
                        requireContext(),
                        "Check-in: $filterTanggal",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            picker.datePicker.minDate = calendar.timeInMillis
            picker.show()
        }

        // ✅ Long click untuk reset tanggal
        tvDate.setOnLongClickListener {
            filterTanggal = ""
            tvDate.text   = "Pilih Tanggal"
            Toast.makeText(requireContext(), "Tanggal direset", Toast.LENGTH_SHORT).show()
            true
        }
    }

    // 🏨 SETUP CARD HOTEL
    private fun setupHotelCards(view: View) {
        val cardIds = listOf(R.id.cardHotel1, R.id.cardHotel2, R.id.cardHotel3)

        cardIds.forEachIndexed { index, cardId ->
            val card  = view.findViewById<CardView>(cardId) ?: return@forEachIndexed
            val hotel = hotelList[index]

            cardItems.add(CardItem(card, hotel))

            card.setOnClickListener {
                Intent(requireContext(), DetailHotelActivity::class.java).apply {
                    putExtra("NAMA_HOTEL", hotel.nama)
                    putExtra("LOKASI",     hotel.lokasi)
                    putExtra("HARGA",      hotel.harga)
                    putExtra("TANGGAL",    filterTanggal) // ✅ Kirim string kosong jika belum dipilih
                    putExtra("DRAWABLE",   hotel.drawable) // ✅ Kirim nama gambar
                    startActivity(this)
                }
            }
        }
    }

    // ✅ FILTER UTAMA
    private fun applyFilter() {
        var adaHasil = false

        cardItems.forEach { item ->
            val cocoKota = filterKota == "Semua Kota" ||
                    item.hotel.kota.equals(filterKota, ignoreCase = true)

            val cocoKeyword = filterKeyword.isEmpty() ||
                    item.hotel.nama.lowercase().contains(filterKeyword) ||
                    item.hotel.kota.lowercase().contains(filterKeyword)

            val tampil = cocoKota && cocoKeyword
            item.card.visibility = if (tampil) View.VISIBLE else View.GONE
            if (tampil) adaHasil = true
        }

        tvEmpty.visibility = if (adaHasil) View.GONE else View.VISIBLE
    }
}