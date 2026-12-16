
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MotorDoctorApp() }
    }
}

@Composable
fun MotorDoctorApp() {
    val navy = Color(0xFF101A29)
    val orange = Color(0xFFF97316)
    var keluhan by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(navy)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("🔧 MOTOR DOCTOR AI",
                color = Color.White, fontSize = 25.sp)
            Text("SMART MOTORCYCLE DIAGNOSTIC",
                color = Color.LightGray, fontSize = 12.sp)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1D2B3E)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📷", fontSize = 45.sp)
                    Text("AMBIL FOTO KOMPONEN MOTOR",
                        color = Color.White)
                    Text("Kamera atau galeri",
                        color = Color.LightGray)
                }
            }

            Text("Jelaskan kerusakan motor",
                color = Color.White)
            OutlinedTextField(
                value = keluhan,
                onValueChange = { keluhan = it },
                placeholder = {
                    Text("Contoh: motor susah hidup...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = orange
                )
            ) {
                Text("MULAI DIAGNOSA AI")
            }

            Text("MENU UTAMA",
                color = Color.White, fontSize = 18.sp)
            Text("📋 Riwayat pemeriksaan",
                color = Color.White)
            Text("📚 Panduan perbaikan",
                color = Color.White)
            Text("🏍️ Honda • Yamaha • Suzuki • Kawasaki",
                color = Color.LightGray, fontSize = 12.sp)
        }
    }
}
