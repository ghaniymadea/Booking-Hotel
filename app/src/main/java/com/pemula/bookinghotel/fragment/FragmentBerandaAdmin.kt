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

class FragmentBerandaAdmin : Fragment(R.layout.fragment_berandaadmin) {

    private lateinit var tvTotal: TextView
    private lateinit var tvPending: TextView
    private lateinit var tvConfirmed: TextView
    private lateinit var tvCancelled: TextView
    private lateinit var recycler: RecyclerView

    private lateinit var adapter: BookingAdapter

    private val bookingViewModel: BookingViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTotal     = view.findViewById(R.id.tvTotal)
        tvPending   = view.findViewById(R.id.tvPending)
        tvConfirmed = view.findViewById(R.id.tvConfirmed)
        tvCancelled = view.findViewById(R.id.tvCancelled)
        recycler    = view.findViewById(R.id.recyclerBooking)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        // 🔥 INIT ADAPTER SEKALI SAJA
        adapter = BookingAdapter(
            mutableListOf(),
            onAcc = { booking ->
                bookingViewModel.updateStatus(booking.id, 2)
            },
            onReject = { booking ->
                bookingViewModel.updateStatus(booking.id, 3)
            }
        )

        recycler.adapter = adapter

        observeData()

        bookingViewModel.fetchBooking()
        userViewModel.fetchUser()
    }

    private fun observeData() {

        bookingViewModel.bookingList.observe(viewLifecycleOwner) { bookings ->

            // ✅ HITUNG DASHBOARD
            tvTotal.text     = bookings.size.toString()
            tvPending.text   = bookings.count { it.statusId == 1 }.toString()
            tvConfirmed.text = bookings.count { it.statusId == 2 }.toString()
            tvCancelled.text = bookings.count { it.statusId == 3 }.toString()

            // 🔥 SORT DATA TERBARU (PAKAI ID)
            val latest = bookings
                .sortedByDescending { it.id } // kalau ada createdAt lebih bagus
                .take(3)

            // 🔥 UPDATE DATA TANPA BUAT ADAPTER BARU
            adapter.updateData(latest)
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }

        userViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }
    }
}