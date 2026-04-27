package com.pemula.bookinghotel.Services

import com.pemula.bookinghotel.model.Login
import com.pemula.bookinghotel.model.LoginRespons
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response
interface AuthServices {
    @POST("api/v1/auth/login")
    suspend fun Login_Services(@Body login: Login) : Response<LoginRespons>
}