package com.varanasi.traffic.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.varanasi.traffic.model.AlertCategory
import com.varanasi.traffic.model.TrafficAlert
import com.varanasi.traffic.model.VerificationStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TrafficRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val messaging: FirebaseMessaging = FirebaseMessaging.getInstance()
) {
    fun observePublicAlerts(): Flow<List<TrafficAlert>> = callbackFlow {
        val registration = firestore.collection("alerts")
            .whereEqualTo("visibility", "public")
            .limit(120)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    TrafficAlert(
                        id = doc.id,
                        titleEn = data["titleEn"] as? String ?: "",
                        titleHi = data["titleHi"] as? String ?: "",
                        descriptionEn = data["descriptionEn"] as? String ?: "",
                        descriptionHi = data["descriptionHi"] as? String ?: "",
                        category = AlertCategory.fromKey(data["category"] as? String),
                        locationName = data["locationName"] as? String ?: "",
                        lat = (data["lat"] as? Number)?.toDouble() ?: 25.3176,
                        lng = (data["lng"] as? Number)?.toDouble() ?: 82.9739,
                        dataSource = data["dataSource"] as? String ?: "Citizen Report",
                        verificationStatus = VerificationStatus.fromKey(data["verificationStatus"] as? String),
                        status = data["status"] as? String ?: "active",
                        visibility = data["visibility"] as? String ?: "public",
                        reporterUid = data["reporterUid"] as? String ?: ""
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun submitCitizenReport(
        category: AlertCategory,
        locationName: String,
        titleEn: String,
        titleHi: String,
        descriptionEn: String,
        descriptionHi: String,
        lat: Double,
        lng: Double
    ) {
        val uid = auth.currentUser?.uid ?: error("Sign in required before submitting alerts.")
        val id = "alt_${System.currentTimeMillis()}"
        val payload = hashMapOf(
            "titleEn" to titleEn.trim().take(140),
            "titleHi" to titleHi.trim().take(140),
            "descriptionEn" to descriptionEn.trim().take(800),
            "descriptionHi" to descriptionHi.trim().take(800),
            "category" to category.key,
            "locationName" to locationName.trim().take(160),
            "lat" to lat.coerceIn(24.8, 25.9),
            "lng" to lng.coerceIn(82.4, 83.6),
            "dataSource" to "Citizen Report",
            "verificationStatus" to "pending",
            "status" to "active",
            "visibility" to "public",
            "reporterUid" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("alerts").document(id).set(payload).await()
    }

    suspend fun updateVerification(alertId: String, status: VerificationStatus) {
        val visibility = if (status == VerificationStatus.REJECTED) "archived" else "public"
        val lifecycle = if (status == VerificationStatus.REJECTED) "removed" else "active"
        firestore.collection("alerts").document(alertId).update(
            mapOf(
                "verificationStatus" to status.key,
                "visibility" to visibility,
                "status" to lifecycle,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteAlert(alertId: String) {
        firestore.collection("alerts").document(alertId).delete().await()
    }

    suspend fun setTopicSubscription(category: AlertCategory, enabled: Boolean) {
        if (enabled) messaging.subscribeToTopic(category.topic).await()
        else messaging.unsubscribeFromTopic(category.topic).await()
    }
}
