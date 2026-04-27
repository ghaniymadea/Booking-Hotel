package com.pemula.bookinghotel.controler

import com.pemula.bookinghotel.Services.Client
import com.pemula.bookinghotel.model.Login
import com.pemula.bookinghotel.model.LoginRespons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthControllers {
    private val services= Client.auth
    suspend fun loginController(login: Login): LoginRespons?= withContext(Dispatchers.IO){
        try {
            val  respons= services.Login_Services(login)
            if (respons.isSuccessful){
                return@withContext respons.body()
            }else{
                return@withContext null
            }
        }catch (e: Exception){
            return@withContext null
        }
    }
}