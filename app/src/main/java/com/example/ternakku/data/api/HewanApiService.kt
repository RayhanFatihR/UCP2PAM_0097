package com.example.ternakku.data.api

import com.example.ternakku.data.model.HewanResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface HewanApiService {

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanResponse>
}
