package com.devansh.nammakelsa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devansh.nammakelsa.data.FirestoreHelper
import com.devansh.nammakelsa.data.Worker

@Composable
fun CustomerSearchScreen() {
    val context = LocalContext.current
    var selectedSkill by remember { mutableStateOf("") }
    var workers by remember { mutableStateOf<List<Worker>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedWorker by remember { mutableStateOf<Worker?>(null) }

    val skills = listOf("Painter", "Plumber", "Electrician", "Tiler", "Gardener", "Carpenter")

    // If a worker is selected, show their detail screen
    if (selectedWorker != null) {
        WorkerDetailScreen(
            worker = selectedWorker!!,
            onBack = { selectedWorker = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Find a Worker Near You", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Filter by Skill:", fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))

        skills.chunked(3).forEach { rowSkills ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowSkills.forEach { skill ->
                    FilterChip(
                        selected = selectedSkill == skill,
                        onClick = {
                            selectedSkill = skill
                            isLoading = true
                            FirestoreHelper.searchWorkers(
                                skill = skill,
                                userLat = 12.9716,
                                userLon = 77.5946
                            ) { result ->
                                workers = result
                                isLoading = false
                            }
                        },
                        label = { Text(skill) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(workers) { worker ->
                WorkerCard(
                    worker = worker,
                    onCallClick = {
                        val intent = Intent(Intent.ACTION_DIAL,
                            Uri.parse("tel:${worker.phone}"))
                        context.startActivity(intent)
                    },
                    onCardClick = { selectedWorker = worker }
                )
            }

            if (workers.isEmpty() && !isLoading && selectedSkill.isNotEmpty()) {
                item {
                    Text(
                        "No available $selectedSkill found within 2km.",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun WorkerCard(worker: Worker, onCallClick: () -> Unit, onCardClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(worker.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(worker.skill, fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary)
            Text("₹${worker.dailyRate} / day", fontSize = 14.sp)
            Text(
                if (worker.isAvailable) "✅ Available Today" else "❌ Not Available",
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onCallClick, modifier = Modifier.fillMaxWidth()) {
                Text("📞 Call Now")
            }
        }
    }
}