package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.Viewmodel.BookingViewModel
import com.pemula.bookinghotel.Viewmodel.UserViewModel
import com.pemula.bookinghotel.adapter.BookingAdapter
import java.text.SimpleDateFormat
import java.util.*

class FragmentBerandaAdmin : Fragment(R.layout.fragment_berandaadmin) {

    private lateinit var tvTotal: TextView
    private lateinit var tvPending: TextView
    private lateinit var tvConfirmed: TextView
    private lateinit var tvCancelled: TextView
    private lateinit var tvToday: TextView
    private lateinit var tvYesterday: TextView
    private lateinit var tvWeek: TextView
    private lateinit var recycler: RecyclerView

    private val bookingViewModel: BookingViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTotal     = view.findViewById(R.id.tvTotal)
        tvPending   = view.findViewById(R.id.tvPending)
        tvConfirmed = view.findViewById(R.id.tvConfirmed)
        tvCancelled = view.findViewById(R.id.tvCancelled)
        tvToday     = view.findViewById(R.id.tvToday)
        tvYesterday = view.findViewById(R.id.tvYesterday)
        tvWeek      = view.findViewById(R.id.tvWeek)
        recycler    = view.findViewById(R.id.recyclerBooking)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        observeData()
        bookingViewModel.fetchBooking()
        userViewModel.fetchUser()
    }

    private fun observeData() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = sdf.format(Date())

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = sdf.format(cal.time)

        cal.time = Date()
        cal.add(Calendar.DAY_OF_YEAR, -7)
        val lastWeek = cal.time

        bookingViewModel.bookingList.observe(viewLifecycleOwner) { bookings ->

            // STATISTIK STATUS
            tvTotal.text     = bookings.size.toString()
            tvPending.text   = bookings.count { it.statusId == 1 }.toString()
            tvConfirmed.text = bookings.count { it.statusId == 2 }.toString()
            tvCancelled.text = bookings.count { it.statusId == 3 }.toString()

            // STATISTIK HARIAN
            tvToday.text = bookings.count {
                it.bookingDate == today
            }.toString() + " Booking"

            tvYesterday.text = bookings.count {
                it.bookingDate == yesterday
            }.toString() + " Booking"

            tvWeek.text = bookings.count {
                val date = sdf.parse(it.bookingDate)
                date != null && !date.before(lastWeek)
            }.toString() + " Booking"

            // ✅ PREVIEW 3 DATA TERBARU — pakai BookingAdapter langsung
            val latest = bookings.take(3).toMutableList()
            recycler.adapter = BookingAdapter(
                latest,
                onAcc = { booking ->
                    Toast.makeText(requireContext(), "Acc: ${booking.userName}", Toast.LENGTH_SHORT).show()
                },
                onReject = { booking ->
                    Toast.makeText(requireContext(), "Reject: ${booking.userName}", Toast.LENGTH_SHORT).show()
                }
            )
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }

        userViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }
    }
}