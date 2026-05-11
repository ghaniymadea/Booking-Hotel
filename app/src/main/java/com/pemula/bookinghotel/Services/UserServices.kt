package com.pemula.bookinghotel.Services

import android.R
import com.pemula.bookinghotel.model.User
import retrofit2.Response
import retrofit2.http.*

interface UserServices {

    @GET("api/v1/user")
    suspend fun getUser(): Response<List<User>>

    @GET("api/v1/user/role/{roleId}")
    suspend fun getUserById(
        @Path("roleId") bookingId: R.string
    ): Response<User>

    @POST("api/v1/user")
    suspend fun postUser(): Response<List<User>>


    @DELETE("api/v1/user")
    suspend fun deleteUser(): Response<List<User>>

    @PUT("api/v1/user")
    suspend fun putUser(): Response<List<User>>

}

