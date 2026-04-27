package com.pemula.bookinghotel.fragment

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.Toast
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

    private var checkInDate  = ""
    private var checkOutDate = ""
    private var roomId   = 0
    private var roomName = ""
    private var typeId   = 0   // ← ganti roomType String → typeId Int
    private var price    = 0.0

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

        // Ambil data kamar dari arguments
        roomId   = arguments?.getInt("roomId") ?: 0
        roomName = arguments?.getString("roomName") ?: ""
        typeId   = arguments?.getInt("typeId") ?: 0   // ← ambil typeId Int
        price    = arguments?.getDouble("price") ?: 0.0

        // Tampilkan info kamar
        binding.tvRoomName.text = roomName
        binding.tvRoomType.text = getTipeKamarLabel(typeId)  // ← pakai typeId Int
        binding.tvPrice.text    = "${formatHarga(price.toInt())}/malam"

        // Tombol back
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Date picker check-in
        binding.tvCheckIn.setOnClickListener {
            showDatePicker { tanggal ->
                checkInDate = tanggal
                binding.tvCheckIn.text = tanggal
                hitungTotal()
            }
        }

        // Date picker check-out
        binding.tvCheckOut.setOnClickListener {
            showDatePicker { tanggal ->
                checkOutDate = tanggal
                binding.tvCheckOut.text = tanggal
                hitungTotal()
            }
        }

        // Tombol konfirmasi
        binding.btnKonfirmasi.setOnClickListener {
            kirimBooking()
        }

        observeData()
    }

    // Label tipe kamar berdasarkan typeId dari API /api/v1/types
    private fun getTipeKamarLabel(typeId: Int): String {
        return when (typeId) {
            1    -> "🛏 Standard"
            2    -> "🛏 Deluxe"
            3    -> "🛏🛏 Standard Twin Bed"
            4    -> "🛏🛏 Deluxe Twin Bed"
            else -> "Tipe tidak diketahui"
        }
    }

    private fun showDatePicker(onDate: (String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                val tgl = "$y-${(m + 1).toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
                onDate(tgl)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun hitungTotal() {
        if (checkInDate.isEmpty() || checkOutDate.isEmpty()) return
        try {
            val sdf  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val cin  = sdf.parse(checkInDate)
            val cout = sdf.parse(checkOutDate)
            if (cin != null && cout != null && cout.after(cin)) {
                val days  = ((cout.time - cin.time) / (1000 * 60 * 60 * 24)).toInt()
                val total = days * price
                binding.tvTotalHarga.text =
                    "Total: ${formatHarga(total.toInt())} ($days malam)"
            } else {
                binding.tvTotalHarga.text = "Check-out harus setelah check-in"
            }
        } catch (e: Exception) { }
    }

    private fun kirimBooking() {
        if (checkInDate.isEmpty() || checkOutDate.isEmpty()) {
            Toast.makeText(requireContext(),
                "Pilih tanggal check-in & check-out", Toast.LENGTH_SHORT).show()
            return
        }

        val session  = requireContext().getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        val userId   = session.getInt("USER_ID", 0)
        val userName = session.getString("NAMA_LOGIN", "") ?: ""

        if (userId == 0) {
            Toast.makeText(requireContext(),
                "Sesi login tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        val sdf  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cin  = sdf.parse(checkInDate)
        val cout = sdf.parse(checkOutDate)
        val days = if (cin != null && cout != null)
            ((cout.time - cin.time) / (1000 * 60 * 60 * 24)).toInt() else 1

        val booking = Booking(
            id          = 0,
            userId      = userId,
            roomId      = roomId,
            statusId    = 1,
            bookingDate = checkInDate,
            endDate     = checkOutDate,
            price       = price * days,
            notes       = binding.etNotes.text.toString(),
            days        = days,
            userName    = userName,
            roomName    = roomName
            // roomType dihapus — tidak ada di model Booking
        )

        bookingViewModel.createBooking(booking)
    }

    private fun observeData() {
        bookingViewModel.bookingBerhasil.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), "Booking berhasil!", Toast.LENGTH_LONG).show()
            parentFragmentManager.popBackStack()
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }

        bookingViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.btnKonfirmasi.isEnabled = !isLoading
            binding.btnKonfirmasi.text =
                if (isLoading) "Memproses..." else "KONFIRMASI PEMESANAN"
        }
    }

    private fun formatHarga(harga: Int): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}