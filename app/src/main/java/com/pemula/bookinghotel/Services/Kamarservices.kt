package com.pemula.bookinghotel.Services

import com.pemula.bookinghotel.model.Kamar
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface Kamarservices {
    @GET(value = "api/v1/room")
    suspend fun getKamar(): Response<List<Kamar>>

    @GET("api/v1/room/{roomId}")
    suspend fun getKamarId(): Response<List<Kamar>>

    @DELETE("api/v1/room/{roomId}")
    suspend fun deleteKamarId(): Response<List<Kamar>>

    @POST("api/v1/room")
    suspend fun postKamar(): Response<List<Kamar>>

    @PUT("api/v1/room/{id}")
    suspend fun putKamar(): Response<List<Kamar>>
}