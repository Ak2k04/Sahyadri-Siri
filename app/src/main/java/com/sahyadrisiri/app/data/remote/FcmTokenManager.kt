package com.sahyadrisiri.app.data.remote

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the device's FCM token lifecycle.
 *
 * On app launch, fetches the current FCM token and stores it in the
 * user's Firestore document under `users/{uid}/fcmTokens` array.
 * Handles token refresh by replacing the old token.
 */
@Singleton
class FcmTokenManager @Inject constructor() {

    private val firestore = Firebase.firestore
    private val tag = "FcmTokenManager"

    /**
     * Register the current FCM token for a given user UID.
     * Uses arrayUnion to avoid duplicates.
     */
    suspend fun registerToken(uid: String) {
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            firestore.collection("users")
                .document(uid)
                .set(
                    mapOf("fcmTokens" to FieldValue.arrayUnion(token)),
                    com.google.firebase.firestore.SetOptions.merge()
                )
                .await()
            Log.d(tag, "FCM token registered for user $uid")
        } catch (e: Exception) {
            Log.e(tag, "Failed to register FCM token", e)
        }
    }

    /**
     * Called when the FCM token refreshes. Replaces the old token
     * with the new one in Firestore.
     */
    suspend fun onTokenRefreshed(uid: String, oldToken: String?, newToken: String) {
        try {
            val docRef = firestore.collection("users").document(uid)
            if (oldToken != null) {
                docRef.update("fcmTokens", FieldValue.arrayRemove(oldToken)).await()
            }
            docRef.set(
                mapOf("fcmTokens" to FieldValue.arrayUnion(newToken)),
                com.google.firebase.firestore.SetOptions.merge()
            ).await()
            Log.d(tag, "FCM token refreshed for user $uid")
        } catch (e: Exception) {
            Log.e(tag, "Failed to refresh FCM token", e)
        }
    }
}
