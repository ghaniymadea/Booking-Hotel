package com.pemula.bookinghotel.model

import com.google.gson.annotations.SerializedName

data class Register(

    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("roleId")
    val roleId: Int
)

data class RegisterResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("roleId")
    val roleId: Int
)