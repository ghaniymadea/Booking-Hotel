package com.pemula.bookinghotel.fragment

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pemula.bookinghotel.Viewmodel.BookingViewModel
import com.pemula.bookinghotel.databinding.FragmentFormBookingBinding
import com.pemula.bookinghotel.model.Booking
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class FragmentFormBooking : Fragment() {

    private var _binding: FragmentFormBookingBinding? = null
    private val binding get() = _binding!!

    private val bookingViewModel: BookingViewModel by viewModels()

    private var checkInDate = ""
    private var checkOutDate = ""

    private var roomId = 0
    private var roomName = ""
    private var typeId = 0
    private var price = 0.0

    private val bookedRanges = mutableListOf<Pair<Date, Date>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🔙 BACK SAFE
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            if (isAdded) parentFragmentManager.popBackStack()
        }

        binding.btnBack.setOnClickListener {
            if (isAdded) parentFragmentManager.popBackStack()
        }

        // 🔥 AMBIL DATA
        roomId = arguments?.getInt("roomId") ?: 0
        roomName = arguments?.getString("roomName") ?: ""
        typeId = arguments?.getInt("typeId") ?: 0
        price = arguments?.getDouble("price") ?: 0.0

        Log.d("DEBUG", "roomId = $roomId")

        // ❗ VALIDASI
        if (roomId == 0) {
            context?.let {
                Toast.makeText(it, "Room tidak valid", Toast.LENGTH_SHORT).show()
            }
            if (isAdded) parentFragmentManager.popBackStack()
            return
        }

        // 🔹 SET UI
        binding.tvRoomName.text = roomName
        binding.tvRoomType.text = getTipeKamarLabel(typeId)
        binding.tvPrice.text = "${formatHarga(price.toInt())}/malam"

        // 🔥 LOAD BOOKED DATE
        bookingViewModel.getBookedDates(roomId)

        bookingViewModel.bookedDates.observe(viewLifecycleOwner) { list ->
            bookedRanges.clear()

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            list.forEach {
                try {
                    val start = sdf.parse(it.bookingDate)
                    val end = sdf.parse(it.endDate)

                    if (start != null && end != null) {
                        bookedRanges.add(Pair(start, end))
                    }
                } catch (e: Exception) {
                    Log.e("DATE_PARSE", e.message ?: "Error parse")
                }
            }
        }

        // 🔹 DATE PICKER
        binding.tvCheckIn.setOnClickListener {
            showDatePicker { date ->
                if (isBlocked(date)) {
                    context?.let {
                        Toast.makeText(it, "Tanggal sudah dibooking", Toast.LENGTH_SHORT).show()
                    }
                    return@showDatePicker
                }

                checkInDate = date
                binding.tvCheckIn.text = date
                hitungTotal()
            }
        }

        binding.tvCheckOut.setOnClickListener {
            showDatePicker { date ->
                if (isBlocked(date)) {
                    context?.let {
                        Toast.makeText(it, "Tanggal sudah dibooking", Toast.LENGTH_SHORT).show()
                    }
                    return@showDatePicker
                }

                checkOutDate = date
                binding.tvCheckOut.text = date
                hitungTotal()
            }
        }

        binding.btnKonfirmasi.setOnClickListener {
            kirimBooking()
        }

        observeData()
    }

    // 🔒 BLOCK DATE
    private fun isBlocked(dateString: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dateString) ?: return false

            bookedRanges.any {
                date >= it.first && date <= it.second
            }
        } catch (e: Exception) {
            false
        }
    }

    // 📅 DATE PICKER (SAFE)
    private fun showDatePicker(onDate: (String) -> Unit) {
        if (!isAdded) return

        val cal = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                val date = "$y-${(m + 1).toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
                onDate(date)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // 💰 HITUNG TOTAL (SAFE)
    private fun hitungTotal() {
        if (checkInDate.isEmpty() || checkOutDate.isEmpty()) return

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        try {
            val cin = sdf.parse(checkInDate)
            val cout = sdf.parse(checkOutDate)

            if (cin != null && cout != null && cout.after(cin)) {
                val days = ((cout.time - cin.time) / (1000 * 60 * 60 * 24)).toInt()
                val total = days * price

                binding.tvTotalHarga.text =
                    "Total: ${formatHarga(total.toInt())} ($days malam)"
            } else {
                binding.tvTotalHarga.text = "Check-out harus setelah check-in"
            }
        } catch (e: Exception) {
            binding.tvTotalHarga.text = "Tanggal tidak valid"
        }
    }

    // 📤 BOOKING
    private fun kirimBooking() {

        if (checkInDate.isEmpty() || checkOutDate.isEmpty()) {
            context?.let {
                Toast.makeText(it, "Pilih tanggal dulu", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val session = requireContext()
            .getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)

        val userId = session.getInt("USER_ID", 0)
        val userName = session.getString("NAMA_LOGIN", "") ?: ""

        if (userId == 0) {
            context?.let {
                Toast.makeText(it, "Login dulu", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cin = sdf.parse(checkInDate)
        val cout = sdf.parse(checkOutDate)

        val days = if (cin != null && cout != null)
            ((cout.time - cin.time) / (1000 * 60 * 60 * 24)).toInt()
        else 1

        val booking = Booking(
            id = 0,
            userId = userId,
            roomId = roomId,
            statusId = 1,
            bookingDate = checkInDate,
            endDate = checkOutDate,
            price = price * days,
            notes = binding.etNotes.text.toString(),
            days = days,
            userName = userName,
            roomName = roomName
        )

        bookingViewModel.createBooking(booking)
    }

    // 👀 OBSERVER
    private fun observeData() {

        bookingViewModel.bookingBerhasil.observe(viewLifecycleOwner) {
            context?.let {
                Toast.makeText(it, "Booking berhasil!", Toast.LENGTH_LONG).show()
            }
            if (isAdded) parentFragmentManager.popBackStack()
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { msg ->
            val finalMsg = if (msg.contains("500") || msg.contains("booked")) {
                "Kamar sudah dibooking"
            } else msg

            context?.let {
                Toast.makeText(it, finalMsg, Toast.LENGTH_LONG).show()
            }
        }

        bookingViewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.btnKonfirmasi.isEnabled = !loading
            binding.btnKonfirmasi.text =
                if (loading) "Memproses..." else "KONFIRMASI PEMESANAN"
        }
    }

    private fun formatHarga(harga: Int): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }

    private fun getTipeKamarLabel(typeId: Int): String {
        return when (typeId) {
            1 -> "Standard"
            2 -> "Deluxe"
            3 -> "Standard Twin"
            4 -> "Deluxe Twin"
            else -> "Unknown"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}