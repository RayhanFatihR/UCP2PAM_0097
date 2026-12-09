package com.example.ternakku.data.repository

import com.example.ternakku.data.api.RetrofitClient
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import retrofit2.Response

class AuthRepository {

    suspend fun login(
        email: String,
        password: String
    ): Response<LoginResponse> {

        val request = LoginRequest(
            email = email,
            password = password
        )

        return RetrofitClient.instance.login(request)
    }
}
