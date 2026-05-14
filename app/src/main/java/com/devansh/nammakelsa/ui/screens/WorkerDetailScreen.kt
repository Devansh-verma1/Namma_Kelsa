package com.devansh.nammakelsa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devansh.nammakelsa.data.Worker

@Composable
fun WorkerDetailScreen(worker: Worker, onBack: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(onClick = onBack) {
            Text("← Back")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(worker.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Skill: ${worker.skill}", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Rate: ₹${worker.dailyRate} / day", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Phone: ${worker.phone}", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))

        val statusText = if (worker.isAvailable) "✅ Available Today" else "❌ Not Available"
        Text(statusText, fontSize = 16.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phone}"))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("📞 Call Now", fontSize = 16.sp)
        }
    }
}