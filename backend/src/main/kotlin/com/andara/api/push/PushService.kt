package com.andara.api.push

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.AndroidConfig
import com.google.firebase.messaging.AndroidNotification
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.MessagingErrorCode
import com.google.firebase.messaging.MulticastMessage
import com.google.firebase.messaging.Notification
import org.slf4j.LoggerFactory
import java.io.FileInputStream

/** Envío de notificaciones push. Devuelve los tokens inválidos para borrarlos. */
interface PushService {
    fun send(tokens: List<String>, title: String, body: String, data: Map<String, String>): List<String>
}

/** Sin credenciales de Firebase: solo registra en el log (desarrollo y pruebas). */
class LoggingPushService : PushService {
    private val log = LoggerFactory.getLogger("Push")
    override fun send(tokens: List<String>, title: String, body: String, data: Map<String, String>): List<String> {
        log.info("Push deshabilitado. Se enviaría a ${tokens.size} dispositivos: $title — $body $data")
        return emptyList()
    }
}

/** Firebase Admin SDK. La cuenta de servicio vive solo en el servidor, nunca en la app. */
class FirebasePushService(credentialsPath: String) : PushService {
    private val log = LoggerFactory.getLogger("Push")
    private val messaging: FirebaseMessaging

    init {
        val options = FirebaseOptions.builder()
            .setCredentials(FileInputStream(credentialsPath).use { GoogleCredentials.fromStream(it) })
            .build()
        val app = FirebaseApp.getApps().firstOrNull() ?: FirebaseApp.initializeApp(options)
        messaging = FirebaseMessaging.getInstance(app)
    }

    override fun send(tokens: List<String>, title: String, body: String, data: Map<String, String>): List<String> {
        if (tokens.isEmpty()) return emptyList()
        val invalid = mutableListOf<String>()
        tokens.chunked(500).forEach { chunk ->
            val message = MulticastMessage.builder()
                .addAllTokens(chunk)
                .setNotification(Notification.builder().setTitle(title).setBody(body).build())
                .putAllData(data)
                .setAndroidConfig(
                    AndroidConfig.builder()
                        .setNotification(AndroidNotification.builder().setChannelId(CHANNEL_ID).build())
                        .build(),
                )
                .build()
            val result = messaging.sendEachForMulticast(message)
            result.responses.forEachIndexed { i, r ->
                val code = r.exception?.messagingErrorCode
                if (code == MessagingErrorCode.UNREGISTERED || code == MessagingErrorCode.INVALID_ARGUMENT) invalid += chunk[i]
            }
            log.info("Push enviado: ${result.successCount} ok, ${result.failureCount} con error")
        }
        return invalid
    }

    private companion object {
        /** Debe coincidir con NotificationHelper.CHANNEL_ID de la app. */
        const val CHANNEL_ID = "andara_general"
    }
}
