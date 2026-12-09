
package com.example.ternakku.data.model

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)
