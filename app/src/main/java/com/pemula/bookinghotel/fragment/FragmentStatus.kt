package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.*
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.StatusAdapter
import com.pemula.bookinghotel.Viewmodel.BookingViewModel

class FragmentStatus : Fragment() {

    private val bookingViewModel: BookingViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_status, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerStatus)
        val tvKosong = view.findViewById<TextView>(R.id.tvKosong)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        // 🔥 Observe data dari API
        bookingViewModel.bookingList.observe(viewLifecycleOwner) { bookings ->
            if (bookings.isEmpty()) {
                tvKosong.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            } else {
                tvKosong.visibility = View.GONE
                recycler.visibility = View.VISIBLE
                recycler.adapter = StatusAdapter(bookings)
            }
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }

        // 🔥 Ambil data dari API
        bookingViewModel.fetchBooking()
    }

    // 🔥 Refresh saat tab dibuka
    override fun onResume() {
        super.onResume()
        bookingViewModel.fetchBooking()
    }
}