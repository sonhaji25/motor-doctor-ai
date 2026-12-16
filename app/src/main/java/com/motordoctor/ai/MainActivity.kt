
package com.motordoctor.ai

import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.app.Activity
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

private val Navy = Color(0xFF101A29)
private val Panel = Color(0xFF1D2B3E)
private val Orange = Color(0xFFFF7A18)
private val White = Color.White
private val Muted = Color(0xFFB7C2D0)

private const val SERVER_URL =
    "https://motor-doctor-ai.sonhaji2504.workers.dev"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MotorDoctorApp()
        }
    }
}

@Composable
fun MotorDoctorApp() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var keluhan by remember { mutableStateOf("") }
    var merek by remember { mutableStateOf("Honda") }
    var foto by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoKamera by remember { mutableStateOf<Bitmap?>(null) }
    var pesan by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val galeri = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            foto = uri
            fotoKamera = null
            pesan = "Foto galeri berhasil dipilih."
            diagnosis = ""
        }
    }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoKamera = bitmap
            foto = null
            pesan = "Foto kamera berhasil diambil."
            diagnosis = ""
        } else {
            pesan = "Pengambilan foto dibatalkan."
        }
    }

    val suara = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val hasil = result.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            if (!hasil.isNullOrEmpty()) {
                keluhan = hasil[0]
                pesan = "Perintah suara berhasil diterima."
            }
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "🔧 MOTOR DOCTOR AI",
                color = White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "SMART MOTORCYCLE DIAGNOSTIC",
                color = Muted,
                fontSize = 11.sp
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "MOTORCYCLE SERVICE CENTER",
                        color = Orange,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Diagnosa kerusakan motor lebih mudah.",
                        color = White,
                        fontSize = 21.sp
                    )

                    Text(
                        "Foto komponen dan jelaskan gejala kerusakan.",
                        color = Muted
                    )
                }
            }

            Text("PILIH MEREK MOTOR", color = White)

            listOf(
                listOf("Honda", "Yamaha", "Suzuki"),
                listOf("Kawasaki", "Vespa")
            ).forEach { group ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    group.forEach { brand ->
                        FilterChip(
                            selected = merek == brand,
                            onClick = { merek = brand },
                            label = { Text(brand) }
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📷", fontSize = 42.sp)

                    Text(
                        "FOTO KOMPONEN MOTOR",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { kamera.launch(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Orange
                            )
                        ) {
                            Text("KAMERA")
                        }

                        OutlinedButton(
                            onClick = { galeri.launch("image/*") }
                        ) {
                            Text("GALERI", color = White)
                        }
                    }

                    if (foto != null || fotoKamera != null) {
                        Spacer(Modifier.height(12.dp))

                        AsyncImage(
                            model = fotoKamera ?: foto,
                            contentDescription = "Foto motor",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Text(
                "JELASKAN KELUHAN MOTOR",
                color = White
            )

            OutlinedTextField(
                value = keluhan,
                onValueChange = { keluhan = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Contoh: motor susah hidup, mesin berisik...")
                },
                minLines = 3
            )

            Button(
                onClick = {
                    try {
                        val intent = Intent(
                            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                        ).apply {
                            putExtra(
                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                            )
                            putExtra(
                                RecognizerIntent.EXTRA_LANGUAGE,
                                "id-ID"
                            )
                            putExtra(
                                RecognizerIntent.EXTRA_PROMPT,
                                "Ceritakan kerusakan motor Anda"
                            )
                        }

                        suara.launch(intent)
                    } catch (e: Exception) {
                        pesan = "Fitur suara tidak tersedia."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Panel
                )
            ) {
                Text(
                    "🎙️ BICARA / PERINTAH SUARA",
                    color = White
                )
            }

            Button(
                onClick = {
                    if (keluhan.isBlank() &&
                        foto == null && fotoKamera == null
                    ) {
                        pesan = "Masukkan keluhan atau pilih foto dahulu."
                    } else {
                        loading = true
                        diagnosis = ""
                        pesan = "Menghubungkan ke MOTOR DOCTOR AI..."

                        scope.launch {
                            try {
                                val hasil = withContext(Dispatchers.IO) {
                                    val bitmap = fotoKamera ?: foto?.let {
                                        context.contentResolver
                                            .openInputStream(it)
                                            ?.use { stream ->
                                                BitmapFactory.decodeStream(stream)
                                            }
                                    }

                                    var imageData: String? = null

                                    if (bitmap != null) {
                                        imageData = prepareImage(bitmap)
                                    }

                                    requestDiagnosis(
                                        merek = merek,
                                        keluhan = keluhan,
                                        imageBase64 = imageData
                                    )
                                }

                                diagnosis = hasil
                                pesan = "Diagnosis berhasil diterima!"

                            } catch (e: Exception) {
                                pesan = "Gagal: ${e.message ?: "Periksa koneksi internet."}"
                            } finally {
                                loading = false
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange
                )
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(23.dp),
                        color = White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "MULAI DIAGNOSA AI",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (pesan.isNotEmpty()) {
                Text(
                    pesan,
                    color = Orange
                )
            }

            if (diagnosis.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Panel
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.padding(18.dp)
                    ) {
                        Text(
                            "HASIL DIAGNOSIS AI",
                            color = Orange,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            diagnosis,
                            color = White,
                            lineHeight = 23.sp
                        )
                    }
                }
            }

            Text(
                "FITUR UTAMA",
                color = White,
                fontSize = 18.sp
            )

            FeatureCard(
                "🎙️",
                "Perintah suara",
                "Input suara bahasa Indonesia"
            )

            FeatureCard(
                "📋",
                "Diagnosis AI",
                "Analisis foto dan keluhan motor"
            )

            FeatureCard(
                "📚",
                "Panduan perbaikan",
                "Panduan pemeriksaan teknisi"
            )

            Text(
                "Gunakan hasil AI sebagai panduan awal. " +
                "Pastikan pemeriksaan teknisi sebelum perbaikan.",
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

private fun prepareImage(bitmap: Bitmap): String {

    val maxSize = 1280
    val ratio = minOf(
        1f,
        maxSize.toFloat() / maxOf(bitmap.width, bitmap.height)
    )

    var image = if (ratio < 1f) {
        Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    } else {
        bitmap
    }

    var quality = 80
    var bytes: ByteArray

    do {
        val output = ByteArrayOutputStream()
        image.compress(
            Bitmap.CompressFormat.JPEG,
            quality,
            output
        )
        bytes = output.toByteArray()

        if (bytes.size <= 3_000_000) break

        quality -= 10

    } while (quality >= 40)

    if (bytes.size > 3_000_000) {
        image = Bitmap.createScaledBitmap(
            image,
            (image.width * 0.7f).toInt().coerceAtLeast(1),
            (image.height * 0.7f).toInt().coerceAtLeast(1),
            true
        )

        val output = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.JPEG, 65, output)
        bytes = output.toByteArray()
    }

    return Base64.encodeToString(bytes, Base64.NO_WRAP)
}

private fun requestDiagnosis(
    merek: String,
    keluhan: String,
    imageBase64: String?
): String {

    val connection = URL(SERVER_URL).openConnection()
        as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 30000
        connection.readTimeout = 90000
        connection.doOutput = true
        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )

        val body = JSONObject().apply {
            put(
                "prompt",
                "Merek motor: $merek. Keluhan: $keluhan"
            )

            if (imageBase64 != null) {
                put("imageBase64", imageBase64)
                put("mimeType", "image/jpeg")
            }
        }

        connection.outputStream.use {
            it.write(body.toString().toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode

        val responseText = (
            if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
        )?.bufferedReader()?.use {
            it.readText()
        } ?: ""

        val response = JSONObject(responseText)

        if (status !in 200..299) {
            throw Exception(
                response.optString(
                    "detail",
                    response.optString("error", "HTTP $status")
                )
            )
        }

        if (!response.optBoolean("success")) {
            throw Exception(
                response.optString("error", "Diagnosis gagal")
            )
        }

        return response.optString(
            "diagnosis",
            "Belum ada hasil diagnosis."
        )

    } finally {
        connection.disconnect()
    }
}

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 27.sp)

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    title,
                    color = White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    description,
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
