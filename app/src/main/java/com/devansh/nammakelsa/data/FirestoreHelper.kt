package com.devansh.nammakelsa.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlin.math.*

data class Worker(
    val uid: String = "",
    val name: String = "",
    val skill: String = "",
    val dailyRate: String = "",
    val phone: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isAvailable: Boolean = false,
    val photoUrl: String = ""
)

object FirestoreHelper {
    private val db: FirebaseFirestore = Firebase.firestore

    fun saveWorkerProfile(worker: Worker, onSuccess: () -> Unit, onError: (String) -> Unit) {
        db.collection("workers")
            .document(worker.uid)
            .set(worker)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Error saving profile") }
    }

    fun updateAvailability(uid: String, isAvailable: Boolean) {
        db.collection("workers")
            .document(uid)
            .update("isAvailable", isAvailable)
    }

    fun searchWorkers(
        skill: String,
        userLat: Double,
        userLon: Double,
        onResult: (List<Worker>) -> Unit
    ) {
        db.collection("workers")
            .whereEqualTo("isAvailable", true)
            .whereEqualTo("skill", skill)
            .get()
            .addOnSuccessListener { docs ->
                val workers = docs.toObjects(Worker::class.java)
                val nearby = workers.filter { worker ->
                    distanceKm(userLat, userLon, worker.latitude, worker.longitude) <= 2.0
                }
                onResult(nearby)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}