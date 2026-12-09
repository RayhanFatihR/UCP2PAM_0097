package com.example.ternakku.data.model

data class LoginResponse(
    val message: String,
    val token: String,
    val user: User
)

data class User(
    val id: String,
    val username: String
)
