package com.upchiapas.kt_demohilt.features.auth.data.datasources.push

import com.google.firebase.messaging.FirebaseMessaging
import jakarta.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/** Obtiene el token FCM del dispositivo (null si Firebase no está disponible). */
class PushTokenDataSource @Inject constructor() {

    suspend fun currentToken(): String? = suspendCancellableCoroutine { cont ->
        runCatching {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                cont.resume(if (task.isSuccessful) task.result else null)
            }
        }.onFailure { cont.resume(null) }
    }
}
