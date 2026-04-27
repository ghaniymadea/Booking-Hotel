package com.pemula.bookinghotel.Services

import com.pemula.bookinghotel.model.Booking
import retrofit2.Response
import retrofit2.http.*

interface BookingServices {

    // Mengambil semua data booking
    @GET("api/v1/booking")
    suspend fun getBooking(): Response<List<Booking>>

    // Mengambil satu data booking berdasarkan ID
    @GET("api/v1/booking/{bookingId}")
    suspend fun getBookingById(
        @Path("bookingId") bookingId: Int
    ): Response<Booking>

    // Menambah booking baru
    @POST("api/v1/booking")
    suspend fun createBooking(
        @Body booking: Booking
    ): Response<Booking>

    // Memperbarui status booking (sesuai gambar: {bookingId}/{statusId})
    @PUT("api/v1/booking/{bookingId}/{statusId}")
    suspend fun updateBookingStatus(
        @Path("bookingId") bookingId: Int,
        @Path("statusId") statusId: Int
    ): Response<Booking>

    // Menghapus data booking
    @DELETE("api/v1/booking/{bookingId}")
    suspend fun deleteBooking(
        @Path("bookingId") bookingId: Int
    ): Response<Unit>
}