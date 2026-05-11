package com.pemula.bookinghotel.Services

import com.pemula.bookinghotel.model.Login
import com.pemula.bookinghotel.model.LoginRespons
import com.pemula.bookinghotel.model.Register
import com.pemula.bookinghotel.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthServices {

    @POST("api/v1/user")
    suspend fun register(
        @Body request: Register
    ): Response<RegisterResponse>

    @POST("api/v1/auth/login")
    suspend fun Login_Services(
        @Body request: Login
    ): Response<LoginRespons>
}