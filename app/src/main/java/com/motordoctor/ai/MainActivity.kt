
package com.motordoctor.ai

import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.graphics.Bitmap
import android.app.Activity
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import java.util.Locale

private val Navy = Color(0xFF101A29)
private val Panel = Color(0xFF1D2B3E)
private val Orange = Color(0xFFFF7A18)
private val White = Color.White
private val Muted = Color(0xFFB7C2D0)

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

    var keluhan by remember { mutableStateOf("") }
    var merek by remember { mutableStateOf("Honda") }
    var foto by remember { mutableStateOf<android.net.Uri?>(null) }
    var fotoKamera by remember { mutableStateOf<Bitmap?>(null) }
    var pesan by remember { mutableStateOf("") }

    // GALERI
    val galeri = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            foto = uri
            fotoKamera = null
            pesan = "Foto dari galeri berhasil dipilih."
        }
    }

    // KAMERA
    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoKamera = bitmap
            foto = null
            pesan = "Foto kamera berhasil diambil."
        } else {
            pesan = "Pengambilan foto dibatalkan."
        }
    }

    // PERINTAH SUARA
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

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf("Honda", "Yamaha", "Suzuki").forEach {
                    FilterChip(
                        selected = merek == it,
                        onClick = { merek = it },
                        label = { Text(it) }
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf("Kawasaki", "Vespa").forEach {
                    FilterChip(
                        selected = merek == it,
                        onClick = { merek = it },
                        label = { Text(it) }
                    )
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
                            onClick = {
                                kamera.launch(null)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Orange
                            )
                        ) {
                            Text("KAMERA")
                        }

                        OutlinedButton(
                            onClick = {
                                galeri.launch("image/*")
                            }
                        ) {
                            Text("GALERI", color = White)
                        }
                    }

                    if (foto != null || fotoKamera != null) {
                        Spacer(Modifier.height(12.dp))

                        AsyncImage(
                            model = fotoKamera ?: foto,
                            contentDescription = "Foto komponen motor",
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
                    Text("Contoh: motor susah hidup...")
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
                        pesan = "Fitur suara tidak tersedia di HP ini."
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
                    pesan = if (keluhan.isBlank() &&
                        foto == null && fotoKamera == null
                    ) {
                        "Masukkan keluhan atau pilih foto terlebih dahulu."
                    } else {
                        "Data diterima. Diagnosis AI belum terhubung ke server."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange
                )
            ) {
                Text(
                    "MULAI DIAGNOSA",
                    fontWeight = FontWeight.Bold
                )
            }

            if (pesan.isNotEmpty()) {
                Text(
                    pesan,
                    color = Orange
                )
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
                "Riwayat pemeriksaan",
                "Riwayat diagnosis motor"
            )

            FeatureCard(
                "📚",
                "Panduan perbaikan",
                "Panduan pemeriksaan teknisi"
            )
        }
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
