package com.andara.api.routes

import com.andara.api.db.Users
import com.andara.api.db.dbQuery
import com.andara.api.error.badRequest
import com.andara.api.error.conflict
import com.andara.api.error.notFound
import com.andara.api.error.unauthorized
import com.andara.api.model.AuthResponse
import com.andara.api.model.LoginRequest
import com.andara.api.model.RegisterRequest
import com.andara.api.model.Role
import com.andara.api.model.UserDto
import com.andara.api.security.AUTH_JWT
import com.andara.api.security.JwtService
import com.andara.api.security.Passwords
import com.andara.api.security.authUser
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

fun ResultRow.toUserDto() = UserDto(
    id = this[Users.id].value.toString(),
    name = this[Users.name],
    email = this[Users.email],
    role = this[Users.role],
)

fun Route.authRoutes(jwt: JwtService) {
    route("/auth") {
        post("/register") {
            val req = call.receive<RegisterRequest>()
            val name = req.name.trim()
            val email = req.email.trim().lowercase()
            val role = runCatching { Role.valueOf(req.role) }.getOrNull()
                ?: throw badRequest("Rol inválido: usa EXPLORER o BUSINESS_PARTNER")
            if (name.isEmpty()) throw badRequest("El nombre es obligatorio")
            if (!EMAIL_REGEX.matches(email)) throw badRequest("El correo no es válido")
            if (req.password.length < 6) throw badRequest("La contraseña debe tener al menos 6 caracteres")

            val user = dbQuery {
                val exists = Users.selectAll().where { Users.email eq email }.any()
                if (exists) throw conflict("Ya existe una cuenta con ese correo")
                val id = Users.insertAndGetId {
                    it[Users.name] = name
                    it[Users.email] = email
                    it[passwordHash] = Passwords.hash(req.password)
                    it[Users.role] = role.name
                    it[createdAt] = System.currentTimeMillis()
                }
                UserDto(id.value.toString(), name, email, role.name)
            }
            call.respond(HttpStatusCode.Created, AuthResponse(jwt.createToken(user.id.toLong(), role), user))
        }

        post("/login") {
            val req = call.receive<LoginRequest>()
            val email = req.email.trim().lowercase()
            if (email.isEmpty() || req.password.isEmpty()) throw badRequest("Correo y contraseña son obligatorios")
            val row = dbQuery { Users.selectAll().where { Users.email eq email }.singleOrNull() }
            if (row == null || !Passwords.matches(req.password, row[Users.passwordHash])) {
                throw unauthorized("Correo o contraseña incorrectos")
            }
            val user = row.toUserDto()
            call.respond(AuthResponse(jwt.createToken(user.id.toLong(), Role.valueOf(user.role)), user))
        }
    }

    authenticate(AUTH_JWT) {
        get("/users/me") {
            val me = call.authUser()
            val row = dbQuery { Users.selectAll().where { Users.id eq me.id }.singleOrNull() } ?: throw notFound("Usuario")
            call.respond(row.toUserDto())
        }
    }
}
