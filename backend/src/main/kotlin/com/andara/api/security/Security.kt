package com.andara.api.security

import com.andara.api.config.AppConfig
import com.andara.api.error.errorResponse
import com.andara.api.error.forbidden
import com.andara.api.error.unauthorized
import com.andara.api.model.Role
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.response.respond
import org.mindrot.jbcrypt.BCrypt
import java.util.Date

const val AUTH_JWT = "auth-jwt"

class JwtService(private val config: AppConfig) {
    private val algorithm = Algorithm.HMAC256(config.jwtSecret)

    val verifier = JWT.require(algorithm)
        .withIssuer(config.jwtIssuer)
        .withAudience(config.jwtAudience)
        .build()

    fun createToken(userId: Long, role: Role): String = JWT.create()
        .withIssuer(config.jwtIssuer)
        .withAudience(config.jwtAudience)
        .withSubject(userId.toString())
        .withClaim("role", role.name)
        .withExpiresAt(Date(System.currentTimeMillis() + config.jwtExpiresHours * 3_600_000))
        .sign(algorithm)
}

object Passwords {
    fun hash(plain: String): String = BCrypt.hashpw(plain, BCrypt.gensalt(10))
    fun matches(plain: String, hash: String): Boolean = runCatching { BCrypt.checkpw(plain, hash) }.getOrDefault(false)
}

fun Application.configureSecurity(jwtService: JwtService) {
    install(Authentication) {
        jwt(AUTH_JWT) {
            realm = "andara"
            verifier(jwtService.verifier)
            validate { cred ->
                val role = cred.payload.getClaim("role").asString()
                if (cred.payload.subject != null && role != null) JWTPrincipal(cred.payload) else null
            }
            // 401 con el mismo formato JSON que el resto de errores.
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, errorResponse("UNAUTHORIZED", "Token inválido o expirado"))
            }
        }
    }
}

/** Usuario autenticado tomado del JWT. */
data class AuthUser(val id: Long, val role: Role)

fun ApplicationCall.authUser(): AuthUser {
    val principal = principal<JWTPrincipal>() ?: throw unauthorized()
    val id = principal.payload.subject?.toLongOrNull() ?: throw unauthorized()
    val role = runCatching { Role.valueOf(principal.payload.getClaim("role").asString()) }.getOrNull() ?: throw unauthorized()
    return AuthUser(id, role)
}

/** Autorización por rol: 403 si el rol del token no está permitido. */
fun ApplicationCall.requireRole(vararg roles: Role): AuthUser {
    val user = authUser()
    if (user.role !in roles) throw forbidden("Esta acción es solo para ${roles.joinToString { it.name }}")
    return user
}
