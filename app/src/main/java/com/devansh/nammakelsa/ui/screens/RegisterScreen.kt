package com.devansh.nammakelsa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onGoToLogin: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf("") }
    var isWorker by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val skills = listOf("Painter", "Plumber", "Electrician",
        "Tiler", "Gardener", "Carpenter")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text("Create Account", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Join Namma-Kelsa", fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary)

        Spacer(modifier = Modifier.height(24.dp))

        // Account type toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Customer")
            Switch(
                checked = isWorker,
                onCheckedChange = { isWorker = it },
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Text("Worker")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Full Name
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (min 6 characters)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Worker-only fields
        if (isWorker) {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = dailyRate,
                onValueChange = { dailyRate = it },
                label = { Text("Daily Rate (₹)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Select Your Skill:", fontSize = 14.sp,
                modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            skills.chunked(3).forEach { rowSkills ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowSkills.forEach { skill ->
                        FilterChip(
                            selected = selectedSkill == skill,
                            onClick = { selectedSkill = skill },
                            label = { Text(skill) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Register Button
        Button(
            onClick = {
                // Validation
                when {
                    fullName.isBlank() -> { errorMessage = "Enter your full name"; return@Button }
                    phone.isBlank() -> { errorMessage = "Enter your phone number"; return@Button }
                    email.isBlank() -> { errorMessage = "Enter your email"; return@Button }
                    password.length < 6 -> { errorMessage = "Password must be at least 6 characters"; return@Button }
                    isWorker && selectedSkill.isBlank() -> { errorMessage = "Select your skill"; return@Button }
                    isWorker && dailyRate.isBlank() -> { errorMessage = "Enter your daily rate"; return@Button }
                }

                isLoading = true
                errorMessage = ""

                // Create Firebase Auth account
                auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                    .addOnSuccessListener { authResult ->
                        val uid = authResult.user?.uid ?: ""

                        // Save user data to Firestore
                        val userData = hashMapOf(
                            "uid" to uid,
                            "fullName" to fullName,
                            "phone" to phone,
                            "email" to email,
                            "isWorker" to isWorker,
                            "skill" to if (isWorker) selectedSkill else "",
                            "dailyRate" to if (isWorker) dailyRate else "",
                            "isAvailable" to false,
                            "latitude" to 12.9716,
                            "longitude" to 77.5946
                        )

                        db.collection("users")
                            .document(uid)
                            .set(userData)
                            .addOnSuccessListener {
                                isLoading = false
                                onRegisterSuccess()
                            }
                            .addOnFailureListener {
                                isLoading = false
                                errorMessage = "Account created but profile save failed."
                                onRegisterSuccess()
                            }
                    }
                    .addOnFailureListener {
                        isLoading = false
                        errorMessage = "Registration failed: ${it.message}"
                    }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
            else Text("Register", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { onGoToLogin() }) {
            Text("Already have an account? Login here")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}