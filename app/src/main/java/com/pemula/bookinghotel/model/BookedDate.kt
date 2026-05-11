package com.pemula.bookinghotel.model

import com.google.gson.annotations.SerializedName

data class BookedDate(
    @SerializedName("bookingDate")
    val bookingDate: String,

    @SerializedName("endDate")
    val endDate: String
)