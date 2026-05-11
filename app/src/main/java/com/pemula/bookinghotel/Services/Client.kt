package com.pemula.bookinghotel.Services

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Client {
    private const val BASE_URL = "http://192.168.69.20:3001/"

    private val http by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val auth: AuthServices by lazy {
        http.create(AuthServices::class.java)
    }

    val kamar: Kamarservices by lazy {
        http.create(Kamarservices::class.java)
    }

    val user: UserServices by lazy {
        http.create(UserServices::class.java)
    }

    val Booking: BookingServices by lazy {
        http.create(BookingServices::class.java)
    }


}