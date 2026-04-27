package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pemula.bookinghotel.Viewmodel.BookingViewModel
import com.pemula.bookinghotel.adapter.BookingAdapter
import com.pemula.bookinghotel.databinding.FragmentBookingBinding

class FragmentBooking : Fragment() {

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!

    private val bookingViewModel: BookingViewModel by viewModels()
    private lateinit var adapter: BookingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerBooking.layoutManager = LinearLayoutManager(requireContext())

        adapter = BookingAdapter(
            mutableListOf(),
            onAcc = { booking ->
                // 2 = Confirmed
                bookingViewModel.updateStatus(booking.id, 2)
            },
            onReject = { booking ->
                // 3 = Cancelled
                bookingViewModel.updateStatus(booking.id, 3)
            }
        )

        binding.recyclerBooking.adapter = adapter

        observeData()
        bookingViewModel.fetchBooking()
    }

    private fun observeData() {
        bookingViewModel.bookingList.observe(viewLifecycleOwner) { bookings ->
            adapter.updateList(bookings)
        }

        bookingViewModel.statusUpdated.observe(viewLifecycleOwner) { booking ->
            val status = when (booking.statusId) {
                2 -> "dikonfirmasi"
                3 -> "dibatalkan"
                else -> "diperbarui"
            }
            Toast.makeText(requireContext(),
                "Booking ${booking.userName} berhasil $status", Toast.LENGTH_SHORT).show()
        }

        bookingViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }

        bookingViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            // opsional: tampilkan progress jika ada di layout
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}