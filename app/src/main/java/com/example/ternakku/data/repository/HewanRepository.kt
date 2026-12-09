
package com.example.ternakku.data.repository

import com.example.ternakku.data.api.RetrofitClient
import com.example.ternakku.data.model.HewanDetailResponse
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanResponse
import retrofit2.Response

class HewanRepository {

    suspend fun getAllHewan(
        token: String
    ): Response<HewanResponse> {
        return RetrofitClient.hewanInstance.getAllHewan(
            token = "Bearer $token"
        )
    }

    suspend fun createHewan(
        token: String,
        request: HewanRequest
    ): Response<HewanDetailResponse> {
        return RetrofitClient.hewanInstance.createHewan(
            token = "Bearer $token",
            request = request
        )
    }
}
