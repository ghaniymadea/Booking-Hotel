package com.pemula.bookinghotel.Viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pemula.bookinghotel.Services.Client
import com.pemula.bookinghotel.model.Booking
import com.pemula.bookinghotel.model.BookedDate
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {

    val bookingList     = MutableLiveData<List<Booking>>()
    val bookedDates     = MutableLiveData<List<BookedDate>>()
    val error           = MutableLiveData<String>()
    val loading         = MutableLiveData<Boolean>()
    val bookingBerhasil = MutableLiveData<Booking>()
    val statusUpdated   = MutableLiveData<Booking>()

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
                error.value = e.message ?: "Terjadi kesalahan"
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
                    val msg = when (response.code()) {
                        500 -> "Maaf kamar ini sudah dipesan pada tanggal tersebut"
                        409 -> "Kamar sudah dibooking"
                        else -> "Gagal booking: ${response.code()}"
                    }
                    error.value = msg
                }
            } catch (e: Exception) {
                error.value = "Koneksi bermasalah"
            } finally {
                loading.value = false
            }
        }
    }

    fun updateStatus(bookingId: Int, statusId: Int) {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.Booking.updateBookingStatus(bookingId, statusId)
                if (response.isSuccessful) {
                    statusUpdated.value = response.body()
                    fetchBooking()
                } else {
                    error.value = "Gagal update status: ${response.code()}"
                }
            } catch (e: Exception) {
                error.value = e.message ?: "Error update status"
            } finally {
                loading.value = false
            }
        }
    }

    fun getBookedDates(roomId: Int) {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.Booking.getBooking()
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    val result = list
                        .filter { it.roomId == roomId }
                        .map { BookedDate(bookingDate = it.bookingDate, endDate = it.endDate) }
                    bookedDates.value = result
                } else {
                    error.value = "Gagal load booked dates"
                }
            } catch (e: Exception) {
                error.value = "Gagal koneksi"
            } finally {
                loading.value = false
            }
        }
    }
}