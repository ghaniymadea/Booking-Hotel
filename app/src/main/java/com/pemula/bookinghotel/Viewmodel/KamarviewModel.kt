package com.pemula.bookinghotel.Viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pemula.bookinghotel.Services.Client
import com.pemula.bookinghotel.model.Kamar
import com.pemula.bookinghotel.model.UpdateKamarRequest
import kotlinx.coroutines.launch

class KamarviewModel : ViewModel() {

    val kamarList = MutableLiveData<List<Kamar>>()
    val error = MutableLiveData<String>()
    val loading = MutableLiveData<Boolean>()
    val success = MutableLiveData<String>()

    // 🔹 GET DATA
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
                error.value = e.message ?: "Terjadi error"
            } finally {
                loading.value = false
            }
        }
    }

    // 🔥 UPDATE FINAL (SUDAH BENAR)
    fun updateKamar(request: UpdateKamarRequest) {
        viewModelScope.launch {
            loading.value = true
            try {

                val id = request.id

                if (id == 0) {
                    error.value = "ID tidak valid!"
                    return@launch
                }

                val response = Client.kamar.updateKamar(id, request)

                if (response.isSuccessful) {
                    success.value = "Berhasil update kamar"
                    fetchKamar()
                } else {
                    error.value = "Gagal update: ${response.code()}"
                }

            } catch (e: Exception) {
                error.value = e.message ?: "Terjadi kesalahan"
            } finally {
                loading.value = false
            }
        }
    }
}