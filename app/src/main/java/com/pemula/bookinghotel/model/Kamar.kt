package com.pemula.bookinghotel.model

import com.google.gson.annotations.SerializedName

data class Kamar(
    @SerializedName("id") val id: Int,
    @SerializedName("typeId") val typeId: Int,
    @SerializedName("name") val name: String,
    @SerializedName("pricePerNight") val pricePerNight: Int,
    @SerializedName("description") val description: String? = null
)