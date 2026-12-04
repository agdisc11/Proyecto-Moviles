package com.andara.api.config

/** Configuración leída de variables de entorno (ver deploy/.env.example). */
data class AppConfig(
    val port: Int,
    val dbUrl: String,
    val dbUser: String,
    val dbPassword: String,
    val jwtSecret: String,
    val jwtIssuer: String,
    val jwtAudience: String,
    val jwtExpiresHours: Long,
    /** Ruta al JSON de la cuenta de servicio de Firebase; vacío = push deshabilitado. */
    val firebaseCredentials: String?,
    /** Carpeta donde se guardan las fotos subidas. */
    val uploadsDir: String = "uploads",
) {
    companion object {
        fun fromEnv(env: Map<String, String> = System.getenv()): AppConfig = AppConfig(
            port = env["PORT"]?.toIntOrNull() ?: 8080,
            dbUrl = env["DB_URL"] ?: "jdbc:postgresql://localhost:5432/andara",
            dbUser = env["DB_USER"] ?: "andara",
            dbPassword = env["DB_PASSWORD"] ?: "andara",
            jwtSecret = env["JWT_SECRET"] ?: error("Falta la variable JWT_SECRET"),
            jwtIssuer = env["JWT_ISSUER"] ?: "andara-api",
            jwtAudience = env["JWT_AUDIENCE"] ?: "andara-app",
            jwtExpiresHours = env["JWT_EXPIRES_HOURS"]?.toLongOrNull() ?: 24L * 30,
            firebaseCredentials = env["FIREBASE_CREDENTIALS"]?.takeIf { it.isNotBlank() },
            uploadsDir = env["UPLOADS_DIR"] ?: "uploads",
        )
    }
}
