package com.andara.api

import io.ktor.server.http.content.staticFiles
import com.andara.api.config.AppConfig
import com.andara.api.db.DatabaseFactory
import com.andara.api.error.configureErrors
import com.andara.api.push.FirebasePushService
import com.andara.api.push.LoggingPushService
import com.andara.api.push.PushService
import com.andara.api.routes.authRoutes
import com.andara.api.routes.contactRoutes
import com.andara.api.routes.deviceRoutes
import com.andara.api.routes.explorerRoutes
import com.andara.api.routes.offerRoutes
import com.andara.api.security.JwtService
import com.andara.api.security.configureSecurity
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

fun main() {
    val config = AppConfig.fromEnv()
    DatabaseFactory.init(config.dbUrl, config.dbUser, config.dbPassword)
    val push: PushService = config.firebaseCredentials
        ?.let { runCatching { FirebasePushService(it) }.onFailure { e -> LoggerFactory.getLogger("Push").error("Firebase no inició", e) }.getOrNull() }
        ?: LoggingPushService()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") { module(config, push) }.start(wait = true)
}

fun Application.module(config: AppConfig, push: PushService) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; explicitNulls = false; encodeDefaults = true })
    }
    install(CallLogging)
    configureErrors()
    val jwt = JwtService(config)
    configureSecurity(jwt)

    routing {
        get("/") { call.respond(mapOf("name" to "Andara API", "version" to "1.0.0", "docs" to "/docs")) }
        get("/health") { call.respond(mapOf("status" to "ok")) }
        swaggerUI(path = "docs", swaggerFile = "openapi/documentation.yaml")

        authRoutes(jwt)
        contactRoutes()
        deviceRoutes()
        val uploads = java.io.File(config.uploadsDir).apply { mkdirs() }
        staticFiles("/uploads", uploads)
        offerRoutes(push, uploads)
        explorerRoutes()
    }
}
