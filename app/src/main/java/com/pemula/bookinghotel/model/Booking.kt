package com.pemula.bookinghotel.model

import com.google.gson.annotations.SerializedName

data class Booking(
    @SerializedName("id") val id: Int,
    @SerializedName("userId") val userId: Int,
    @SerializedName("roomId") val roomId: Int,
    @SerializedName("statusId") val statusId: Int,
    @SerializedName("bookingDate") val bookingDate: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("price") val price: Double,
    @SerializedName("notes") val notes: String,
    @SerializedName("days") val days: Int,
    @SerializedName("userName") val userName: String,
    @SerializedName("roomName") val roomName: String
)