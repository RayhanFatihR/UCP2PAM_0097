package com.example.ternakku.data.repository

import android.content.Context
import com.example.ternakku.data.api.RetrofitClient
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Hewan
import kotlinx.coroutines.flow.first

class HewanRepository(context: Context) {

    private val tokenManager = TokenManager(context.applicationContext)

    suspend fun getAllHewan(): List<Hewan> {

        val token = tokenManager.token.first()

        if (token.isNullOrBlank()) {
            throw Exception("Sesi login tidak ditemukan. Silakan login kembali.")
        }

        val response = RetrofitClient.hewanInstance.getAllHewan(
            token = "Bearer $token"
        )

        if (response.isSuccessful) {
            val result = response.body()

            if (result != null && result.success) {
                return result.data
            }

            throw Exception(result?.message ?: "Data hewan tidak ditemukan.")
        }

        throw Exception("Gagal mengambil data hewan: HTTP ${response.code()}")
    }
}
