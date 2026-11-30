package com.andara.api.routes

import com.andara.api.db.ContactMessages
import com.andara.api.db.Devices
import com.andara.api.db.dbQuery
import com.andara.api.error.badRequest
import com.andara.api.model.ContactRequest
import com.andara.api.model.ContactResponse
import com.andara.api.model.DeviceRequest
import com.andara.api.security.AUTH_JWT
import com.andara.api.security.authUser
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.post
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import com.andara.api.db.Users

fun Route.contactRoutes() {
    // Público: también se puede escribir sin sesión. Si hay token, se asocia al usuario.
    authenticate(AUTH_JWT, optional = true) {
        post("/contact") {
            val req = call.receive<ContactRequest>()
            if (req.name.isBlank() || req.email.isBlank() || req.message.isBlank()) {
                throw badRequest("Nombre, correo y mensaje son obligatorios")
            }
            val userId = call.principal<JWTPrincipal>()?.payload?.subject?.toLongOrNull()
            dbQuery {
                ContactMessages.insert {
                    it[name] = req.name.trim()
                    it[email] = req.email.trim()
                    it[subject] = req.subject.trim().ifEmpty { "Contacto desde la app" }
                    it[message] = req.message.trim()
                    it[user] = userId?.let { id -> EntityID(id, Users) }
                    it[createdAt] = System.currentTimeMillis()
                }
            }
            call.respond(HttpStatusCode.Created, ContactResponse(true, "Gracias, te responderemos pronto"))
        }
    }
}

fun Route.deviceRoutes() {
    authenticate(AUTH_JWT) {
        /** Asocia el token FCM al usuario de la sesión (al iniciar sesión). */
        post("/devices") {
            val me = call.authUser()
            val req = call.receive<DeviceRequest>()
            if (req.token.isBlank()) throw badRequest("El token es obligatorio")
            dbQuery {
                val now = System.currentTimeMillis()
                val exists = Devices.selectAll().where { Devices.token eq req.token }.any()
                if (exists) {
                    Devices.update({ Devices.token eq req.token }) {
                        it[user] = EntityID(me.id, Users)
                        it[platform] = req.platform
                        it[updatedAt] = now
                    }
                } else {
                    Devices.insert {
                        it[user] = EntityID(me.id, Users)
                        it[token] = req.token
                        it[platform] = req.platform
                        it[updatedAt] = now
                    }
                }
            }
            call.respond(HttpStatusCode.Created, mapOf("ok" to true))
        }

        /** Desasocia el token al cerrar sesión. */
        delete("/devices/{token}") {
            val me = call.authUser()
            val token = call.parameters["token"] ?: throw badRequest("Falta el token")
            dbQuery { Devices.deleteWhere { (Devices.token eq token) and (user eq me.id) } }
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
