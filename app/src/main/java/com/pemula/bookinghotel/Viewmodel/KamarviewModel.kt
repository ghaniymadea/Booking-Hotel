package com.pemula.bookinghotel.Viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pemula.bookinghotel.Services.Client
import com.pemula.bookinghotel.model.Kamar
import kotlinx.coroutines.launch

class KamarviewModel : ViewModel() {

    val kamarList = MutableLiveData<List<Kamar>>()
    val error = MutableLiveData<String>()
    val loading = MutableLiveData<Boolean>()

    fun fetchKamar() {
        viewModelScope.launch {
            loading.value = true
            try {
                val response = Client.kamar.getKamar()
                if (response.isSuccessful) {
                    kamarList.value = response.body() ?: emptyList()
                } else {
                    error.value = "Gagal: ${response.code()}"
                }
            } catch (e: Exception) {
                error.value = e.message
            } finally {
                loading.value = false
            }
        }
    }
}