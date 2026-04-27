package com.pemula.bookinghotel.model

import com.google.gson.annotations.SerializedName

data class Login(
    @SerializedName("email") val Email:String,
    @SerializedName("password")  val Password:String
)

data class LoginRespons(
    @SerializedName("id") val Id : Int,
    @SerializedName("name") val Name : String,
    @SerializedName("email") val  Email: String,
    @SerializedName("roleId") val RoleId : Int,
)