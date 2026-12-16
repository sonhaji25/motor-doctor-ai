
package com.motordoctor.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var pesan by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔧", fontSize = 34.sp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "MOTOR DOCTOR AI",
                        color = White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "SMART MOTORCYCLE DIAGNOSTIC",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
            }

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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Kenali kerusakan motor lebih mudah.",
                        color = White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Periksa gejala, foto komponen, dan dapatkan panduan pemeriksaan.",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                "DIAGNOSA KERUSAKAN",
                color = White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text("Pilih merek motor", color = Muted)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Honda", "Yamaha", "Suzuki").forEach {
                    FilterChip(
                        selected = merek == it,
                        onClick = { merek = it },
                        label = { Text(it) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Orange,
                            selectedLabelColor = White
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Kawasaki", "Vespa").forEach {
                    FilterChip(
                        selected = merek == it,
                        onClick = { merek = it },
                        label = { Text(it) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Orange,
                            selectedLabelColor = White
                        )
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
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "FOTO KOMPONEN MOTOR",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Kamera atau galeri",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            pesan = "Fitur kamera akan dibuat pada tahap berikutnya."
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange
                        )
                    ) {
                        Text("PILIH FOTO MOTOR")
                    }
                }
            }

            Text(
                "JELASKAN KELUHAN MOTOR",
                color = White,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = keluhan,
                onValueChange = { keluhan = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Contoh: motor susah hidup, keluar asap...")
                },
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = Orange,
                    unfocusedBorderColor = Muted,
                    focusedPlaceholderColor = Muted,
                    unfocusedPlaceholderColor = Muted
                )
            )

            Button(
                onClick = {
                    pesan = "Data awal diterima. Fitur diagnosis AI akan dihubungkan berikutnya."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "MULAI DIAGNOSA",
                    fontWeight = FontWeight.Bold
                )
            }

            if (pesan.isNotEmpty()) {
                Text(
                    pesan,
                    color = Orange,
                    fontSize = 13.sp
                )
            }

            Text(
                "FITUR UTAMA",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            FeatureCard("🎙️", "Perintah suara", "Jelaskan kerusakan dengan suara")
            FeatureCard("📋", "Riwayat pemeriksaan", "Lihat hasil pemeriksaan sebelumnya")
            FeatureCard("📚", "Panduan perbaikan", "Panduan pemeriksaan komponen motor")
            FeatureCard("🛠️", "Informasi teknisi", "Catatan dan pemeriksaan lanjutan")

            Text(
                "Mendukung Honda • Yamaha • Suzuki • Kawasaki • Vespa",
                color = Muted,
                fontSize = 11.sp
            )

            Text(
                "MOTOR DOCTOR AI • VERSI 1.2",
                color = Muted,
                fontSize = 10.sp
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
