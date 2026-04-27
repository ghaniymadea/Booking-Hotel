package com.pemula.bookinghotel.Viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pemula.bookinghotel.Services.Client
import com.pemula.bookinghotel.model.Booking
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {

    val bookingList     = MutableLiveData<List<Booking>>()
    val error           = MutableLiveData<String>()
    val loading         = MutableLiveData<Boolean>()
    val bookingBerhasil = MutableLiveData<Booking>()
    val statusUpdated   = MutableLiveData<Booking>() // ← TAMBAH

    fun fetchBooking() {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.Booking.getBooking()
                if (response.isSuccessful) {
                    bookingList.value = response.body() ?: emptyList()
                } else {
                    error.value = "Gagal: ${response.code()}"
                }
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                loading.value = false
            }
        }
    }

    fun createBooking(booking: Booking) {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.Booking.createBooking(booking)
                if (response.isSuccessful) {
                    bookingBerhasil.value = response.body()
                } else {
                    error.value = "Gagal booking: ${response.code()}"
                }
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                loading.value = false
            }
        }
    }

    // ← TAMBAH FUNGSI INI
    fun updateStatus(bookingId: Int, statusId: Int) {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.Booking.updateBookingStatus(bookingId, statusId)
                if (response.isSuccessful) {
                    statusUpdated.value = response.body()
                    fetchBooking() // refresh list otomatis
                } else {
                    error.value = "Gagal update status: ${response.code()}"
                }
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                loading.value = false
            }
        }
    }
}