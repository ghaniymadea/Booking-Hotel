package com.pemula.bookinghotel.Services

import com.pemula.bookinghotel.model.Kamar
import com.pemula.bookinghotel.model.UpdateKamarRequest
import retrofit2.Response
import retrofit2.http.*

interface Kamarservices {

    // 🔹 GET ALL
    @GET("api/v1/room")
    suspend fun getKamar(): Response<List<Kamar>>

    // 🔹 GET BY ID
    @GET("api/v1/room/{roomId}")
    suspend fun getKamarId(
        @Path("roomId") roomId: Int
    ): Response<Kamar>

    // 🔹 DELETE
    @DELETE("api/v1/room/{roomId}")
    suspend fun deleteKamarId(
        @Path("roomId") roomId: Int
    ): Response<Unit>

    // 🔹 POST (TAMBAH)


    @POST("api/v1/room")
    suspend fun postKamar(
        @Body data: Map<String, Any>
    ): Response<Kamar>

    // 🔥 PUT (UPDATE)
    @PUT("api/v1/room/{id}")
    suspend fun updateKamar(
        @Path("id") id: Int,
        @Body request: UpdateKamarRequest
    ): Response<Unit>
}