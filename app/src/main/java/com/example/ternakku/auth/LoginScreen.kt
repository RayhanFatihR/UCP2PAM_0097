package com.example.ternakku.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

private val PrimaryGreen = Color(0xFF2E7D32)
private val LightGreen = Color(0xFFE8F5E9)
private val DarkText = Color(0xFF263238)
private val GrayText = Color(0xFF757575)

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val repository = remember { AuthRepository() }
    val coroutineScope = rememberCoroutineScope()

    val context = LocalContext.current

    val tokenManager = remember(context) {
        TokenManager(context.applicationContext)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(modifier = Modifier.height(35.dp))

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        color = LightGreen,
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🐄",
                    fontSize = 48.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "TernakKU",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kelola peternakan lebih mudah dan teratur",
                fontSize = 14.sp,
                color = GrayText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Selamat Datang!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Silakan masuk ke akun TernakKU Anda.",
                    fontSize = 14.sp,
                    color = GrayText
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            // Input email
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = false
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                placeholder = { Text("Masukkan email Anda") },
                singleLine = true,
                isError = emailError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            )

            if (emailError) {
                Text(
                    text = "Email wajib diisi dengan format yang benar",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input password
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = false
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                placeholder = { Text("Masukkan password Anda") },
                singleLine = true,
                isError = passwordError,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Text(
                            text = if (passwordVisible) "Sembunyi" else "Lihat",
                            color = PrimaryGreen,
                            fontSize = 12.sp
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            )

            if (passwordError) {
                Text(
                    text = "Password wajib diisi",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Tombol login
            Button(
                onClick = {

                    emailError = !email.contains("@") ||
                            !email.substringAfter("@", "").contains(".")

                    passwordError = password.isBlank()
                    message = ""

                    if (!emailError && !passwordError) {

                        coroutineScope.launch {
                            isLoading = true

                            try {
                                val response = repository.login(
                                    email = email.trim(),
                                    password = password
                                )

                                if (response.isSuccessful) {

                                    val result = response.body()

                                    if (result != null &&
                                        result.token.isNotBlank()
                                    ) {

                                        // Simpan JWT dan informasi pengguna
                                        tokenManager.saveToken(
                                            token = result.token,
                                            userId = result.user.id,
                                            username = result.user.username
                                        )

                                        message = ""
                                        onLoginSuccess()

                                    } else {
                                        message = "Respons login dari server tidak valid."
                                    }

                                } else {

                                    val errorResponse =
                                        response.errorBody()?.string()

                                    message = try {
                                        JSONObject(errorResponse ?: "")
                                            .optString(
                                                "message",
                                                "Login gagal. Periksa akun Anda."
                                            )
                                    } catch (e: Exception) {
                                        "Login gagal. Periksa email dan password Anda."
                                    }
                                }

                            } catch (e: IOException) {
                                message = "Tidak dapat terhubung ke server. Periksa jaringan Anda."

                            } catch (e: Exception) {
                                message = "Terjadi kesalahan: ${
                                    e.localizedMessage ?: "Silakan coba lagi."
                                }"

                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen
                )
            ) {

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Masuk",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Pesan hasil login
            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "TernakKU © 2026",
                fontSize = 12.sp,
                color = GrayText
            )

            Spacer(modifier = Modifier.height(25.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    TernakKUTheme {
        LoginScreen(onLoginSuccess = {})
    }
}
