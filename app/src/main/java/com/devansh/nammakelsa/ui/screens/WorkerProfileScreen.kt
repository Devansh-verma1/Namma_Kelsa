package com.devansh.nammakelsa.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.devansh.nammakelsa.data.FirestoreHelper
import com.devansh.nammakelsa.data.Worker
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerProfileScreen() {
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    val uid = currentUser?.uid ?: ""
    val displayName = currentUser?.email?.substringBefore("@") ?: "Worker"
    val context = LocalContext.current

    var phone by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf("") }
    var isAvailable by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var locationArea by remember { mutableStateOf("") }
    var locationCity by remember { mutableStateOf("") }

    var profilePhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var galleryUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var uploadMessage by remember { mutableStateOf("") }

    val skills = listOf("Painter", "Plumber", "Electrician", "Tiler", "Gardener", "Carpenter")

    // Create camera URI safely
    val cameraImageUri: Uri? = remember {
        try {
            val file = File(context.cacheDir, "profile_photo.jpg").also {
                it.parentFile?.mkdirs()
                if (!it.exists()) it.createNewFile()
            }
            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraImageUri != null) {
            profilePhotoUri = cameraImageUri
        }
    }

    // Gallery launcher for profile photo
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { profilePhotoUri = it } }

    // Work gallery picker
    val workGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        galleryUris = if (uris.size > 3) {
            uploadMessage = "⚠️ Max 3 photos allowed"
            uris.take(3)
        } else {
            uploadMessage = "${uris.size} photo(s) selected"
            uris
        }
    }

    // Camera permission launcher — opens camera immediately after grant
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // Permission just granted — open camera NOW
            cameraImageUri?.let { cameraLauncher.launch(it) }
        } else {
            isError = true
            savedMessage = "⚠️ Camera denied. Use Gallery instead."
        }
    }

    // Helper function to open camera
    fun openCamera() {
        val alreadyGranted = context.checkSelfPermission(
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (alreadyGranted) {
            // Permission already there — open camera directly
            cameraImageUri?.let { cameraLauncher.launch(it) }
        } else {
            // Ask for permission — camera opens in the callback above
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(Unit) {
        savedMessage = if (uid.isBlank()) "⚠️ Not logged in!"
        else "Logged in as: $displayName"
        isError = uid.isBlank()
    }

    // Photo source dialog
    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Add Profile Photo") },
            text = { Text("Choose photo source") },
            confirmButton = {
                TextButton(onClick = {
                    showPhotoDialog = false
                    openCamera()
                }) {
                    Text("📷 Camera")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPhotoDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("🖼️ Gallery")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("My Profile", fontSize = 24.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Welcome, $displayName", fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = savedMessage,
            color = if (isError) Color.Red else Color(0xFF2E7D32),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Profile Photo ──
        Text("Profile Photo:", fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable { showPhotoDialog = true },
            contentAlignment = Alignment.Center
        ) {
            if (profilePhotoUri != null) {
                AsyncImage(
                    model = profilePhotoUri,
                    contentDescription = "Profile Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    "📷\nTap to add",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Phone ──
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Daily Rate ──
        OutlinedTextField(
            value = dailyRate,
            onValueChange = { dailyRate = it },
            label = { Text("Daily Rate (₹)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Location ──
        Text("Location:", fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = locationArea,
            onValueChange = { locationArea = it },
            label = { Text("Area / Neighbourhood (e.g. Rajajinagar)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = locationCity,
            onValueChange = { locationCity = it },
            label = { Text("City (e.g. Bengaluru)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Skill ──
        Text("Select Your Skill:", fontSize = 14.sp)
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

        Spacer(modifier = Modifier.height(16.dp))

        // ── Work Gallery ──
        Text("Work Gallery (up to 3 photos):", fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                val uri = galleryUris.getOrNull(index)
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .clickable { workGalleryPicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (uri != null) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Work photo ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            "+ Photo", fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        if (uploadMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(uploadMessage, fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Availability Toggle ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Available for Work Today", fontSize = 16.sp)
            Switch(
                checked = isAvailable,
                onCheckedChange = { newValue ->
                    isAvailable = newValue
                    if (uid.isNotBlank()) {
                        FirestoreHelper.updateAvailability(uid, newValue)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Save Button ──
        Button(
            onClick = {
                when {
                    uid.isBlank() -> {
                        isError = true
                        savedMessage = "❌ Not logged in!"
                    }
                    selectedSkill.isBlank() -> {
                        isError = true
                        savedMessage = "❌ Please select a skill"
                    }
                    phone.isBlank() -> {
                        isError = true
                        savedMessage = "❌ Please enter phone number"
                    }
                    locationArea.isBlank() || locationCity.isBlank() -> {
                        isError = true
                        savedMessage = "❌ Please enter your location"
                    }
                    else -> {
                        isError = false
                        savedMessage = "⏳ Saving..."
                        val storage = FirebaseStorage.getInstance()

                        profilePhotoUri?.let { uri ->
                            storage.reference
                                .child("profiles/$uid/profile.jpg")
                                .putFile(uri)
                        }

                        galleryUris.forEachIndexed { index, uri ->
                            storage.reference
                                .child("gallery/$uid/photo_$index.jpg")
                                .putFile(uri)
                        }

                        val worker = Worker(
                            uid = uid,
                            name = displayName,
                            skill = selectedSkill,
                            dailyRate = dailyRate,
                            phone = phone,
                            isAvailable = isAvailable,
                            latitude = 12.9716,
                            longitude = 77.5946,
                            photoUrl = profilePhotoUri?.toString() ?: ""
                        )
                        FirestoreHelper.saveWorkerProfile(
                            worker,
                            onSuccess = {
                                isError = false
                                savedMessage = "✅ Profile saved! ($locationArea, $locationCity)"
                            },
                            onError = { err ->
                                isError = true
                                savedMessage = "❌ Error: $err"
                            }
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Save Profile", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}