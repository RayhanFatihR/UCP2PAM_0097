
package com.example.ternakku.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HewanListScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val tokenManager = remember {
        TokenManager(context.applicationContext)
    }
    val repository = remember {
        HewanRepository()
    }
    val scope = rememberCoroutineScope()

    var daftarHewan by remember {
        mutableStateOf<List<Hewan>>(emptyList())
    }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableStateOf(0) }
    var showForm by remember { mutableStateOf(false) }

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }

    LaunchedEffect(refreshKey) {
        loading = true
        errorMessage = null

        try {
            val token = tokenManager.token.first()

            if (token.isNullOrBlank()) {
                errorMessage = "Sesi login tidak ditemukan. Silakan login kembali."
            } else {
                val response = repository.getAllHewan(token)

                if (response.isSuccessful) {
                    val result = response.body()
                    if (result != null && result.success) {
                        daftarHewan = result.data
                    } else {
                        errorMessage = result?.message ?: "Gagal membaca data."
                    }
                } else {
                    errorMessage = "Gagal mengambil data. Kode: ${response.code()}"
                }
            }
        } catch (e: Exception) {
            errorMessage = "Koneksi gagal: ${e.message}"
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Data Hewan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onBack) {
                Text("Kembali")
            }
        }

        Button(
            onClick = { showForm = !showForm },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (showForm) "Tutup Form" else "+ Tambah Hewan")
        }

        if (showForm) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama hewan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis hewan (Sapi/Kambing)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal lahir (YYYY-MM-DD, opsional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (angka)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        saving = true
                        errorMessage = null
                        successMessage = null

                        try {
                            val token = tokenManager.token.first()

                            if (token.isNullOrBlank()) {
                                errorMessage = "Silakan login kembali."
                            } else if (
                                nama.isBlank() ||
                                jenis.isBlank() ||
                                harga.toIntOrNull() == null
                            ) {
                                errorMessage = "Nama, jenis, dan harga wajib diisi dengan benar."
                            } else if (
                                tanggalLahir.isNotBlank() &&
                                !tanggalLahir.matches(
                                    Regex("\\d{4}-\\d{2}-\\d{2}")
                                )
                            ) {
                                errorMessage = "Format tanggal harus YYYY-MM-DD."
                            } else {
                                val request = HewanRequest(
                                    nama = nama.trim(),
                                    jenis = jenis.trim(),
                                    tanggal_lahir = tanggalLahir.trim()
                                        .ifBlank { null },
                                    harga = harga.toInt(),
                                    status = "tersedia"
                                )

                                val response = repository.createHewan(
                                    token,
                                    request
                                )

                                if (response.isSuccessful &&
                                    response.body()?.success == true
                                ) {
                                    nama = ""
                                    jenis = ""
                                    tanggalLahir = ""
                                    harga = ""
                                    showForm = false
                                    successMessage = "Hewan berhasil ditambahkan!"
                                    refreshKey++
                                } else {
                                    errorMessage = response.body()?.message
                                        ?: "Gagal menambahkan hewan. Kode: ${response.code()}"
                                }
                            }
                        } catch (e: Exception) {
                            errorMessage = "Gagal menyimpan: ${e.message}"
                        } finally {
                            saving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving
            ) {
                if (saving) {
                    CircularProgressIndicator()
                } else {
                    Text("Simpan Hewan")
                }
            }
        }

        successMessage?.let {
            Text(it, color = Color(0xFF2E7D32))
        }

        errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { refreshKey++ },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && !saving
        ) {
            Text("↻ Refresh Data")
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            loading -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Memuat data hewan...")
                }
            }

            daftarHewan.isEmpty() -> {
                Text("Belum ada data hewan.")
            }

            else -> {
                Text(
                    "Total hewan: ${daftarHewan.size}",
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftarHewan, key = { it.id }) { hewan ->
                        HewanCard(hewan)
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan) {
    val formatRupiah = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                hewan.nama,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
            Text("Jenis: ${hewan.jenis}")
            Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
            Text("Harga: ${formatRupiah.format(hewan.harga)}")
            Text(
                "Status: ${hewan.status.uppercase()}",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
