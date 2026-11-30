package com.andara.api.routes

import com.andara.api.db.Places
import com.andara.api.db.RoutePoints
import com.andara.api.db.Routes
import com.andara.api.db.Users
import com.andara.api.db.dbQuery
import com.andara.api.error.badRequest
import com.andara.api.error.forbidden
import com.andara.api.error.notFound
import com.andara.api.model.PlaceDto
import com.andara.api.model.PlaceRequest
import com.andara.api.model.Role
import com.andara.api.model.RouteDto
import com.andara.api.model.RoutePointDto
import com.andara.api.model.RouteRequest
import com.andara.api.security.AUTH_JWT
import com.andara.api.security.requireRole
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.batchInsert
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.Column

private val ROUTE_STATUSES = setOf("ACTIVE", "PAUSED", "COMPLETED")

private fun ApplicationCall.idParam(): Long = parameters["id"]?.toLongOrNull() ?: throw badRequest("Id inválido")

/** Verifica que el registro exista y sea del usuario (404 / 403). */
private suspend fun checkOwner(table: LongIdTable, userCol: Column<EntityID<Long>>, id: Long, userId: Long, what: String) = dbQuery {
    val row = table.selectAll().where { table.id eq id }.singleOrNull() ?: throw notFound(what)
    if (row[userCol].value != userId) throw forbidden("Este recurso pertenece a otro usuario")
}

private fun ResultRow.toRouteDto(points: List<RoutePointDto>? = null) = RouteDto(
    id = this[Routes.id].value,
    name = this[Routes.name],
    startTime = this[Routes.startTime],
    endTime = this[Routes.endTime],
    totalSteps = this[Routes.totalSteps],
    totalDistanceMeters = this[Routes.totalDistanceMeters],
    status = this[Routes.status],
    points = points,
)

private fun ResultRow.toPlaceDto() = PlaceDto(
    id = this[Places.id].value,
    name = this[Places.name],
    note = this[Places.note],
    latitude = this[Places.latitude],
    longitude = this[Places.longitude],
    photoUrl = this[Places.photoUrl],
    createdAt = this[Places.createdAt],
)

private fun RouteRequest.validate() {
    if (status !in ROUTE_STATUSES) throw badRequest("Estado inválido: ${ROUTE_STATUSES.joinToString()}")
    if (totalSteps < 0 || totalDistanceMeters < 0) throw badRequest("Pasos y distancia no pueden ser negativos")
    if (endTime != null && endTime < startTime) throw badRequest("La hora de fin es anterior al inicio")
}

private fun PlaceRequest.validate() {
    if (name.isBlank()) throw badRequest("El nombre del lugar es obligatorio")
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) throw badRequest("Coordenadas inválidas")
}

private fun insertPoints(routeId: Long, points: List<RoutePointDto>) {
    RoutePoints.batchInsert(points, shouldReturnGeneratedValues = false) { p ->
        this[RoutePoints.route] = EntityID(routeId, Routes)
        this[RoutePoints.latitude] = p.latitude
        this[RoutePoints.longitude] = p.longitude
        this[RoutePoints.speedMps] = p.speedMps
        this[RoutePoints.timestamp] = p.timestampMillis
    }
}

private fun pointsOf(routeId: Long) = RoutePoints.selectAll().where { RoutePoints.route eq routeId }
    .orderBy(RoutePoints.timestamp, SortOrder.ASC)
    .map { RoutePointDto(it[RoutePoints.latitude], it[RoutePoints.longitude], it[RoutePoints.speedMps], it[RoutePoints.timestamp]) }

fun Route.explorerRoutes() {
    authenticate(AUTH_JWT) {
        // ---------- Proceso 1: recorridos ----------
        route("/routes") {
            get {
                val me = call.requireRole(Role.EXPLORER)
                val routes = dbQuery {
                    Routes.selectAll().where { Routes.user eq me.id }
                        .orderBy(Routes.startTime, SortOrder.DESC).map { it.toRouteDto() }
                }
                call.respond(routes)
            }
            get("/{id}") {
                val me = call.requireRole(Role.EXPLORER)
                val id = call.idParam()
                checkOwner(Routes, Routes.user, id, me.id, "Recorrido")
                val dto = dbQuery { Routes.selectAll().where { Routes.id eq id }.single().toRouteDto(pointsOf(id)) }
                call.respond(dto)
            }
            post {
                val me = call.requireRole(Role.EXPLORER)
                val req = call.receive<RouteRequest>().also { it.validate() }
                val dto = dbQuery {
                    val id = Routes.insertAndGetId {
                        it[user] = EntityID(me.id, Users)
                        it[name] = req.name.trim().ifEmpty { "Recorrido" }
                        it[startTime] = req.startTime
                        it[endTime] = req.endTime
                        it[totalSteps] = req.totalSteps
                        it[totalDistanceMeters] = req.totalDistanceMeters
                        it[status] = req.status
                    }.value
                    insertPoints(id, req.points)
                    Routes.selectAll().where { Routes.id eq id }.single().toRouteDto(pointsOf(id))
                }
                call.respond(HttpStatusCode.Created, dto)
            }
            put("/{id}") {
                val me = call.requireRole(Role.EXPLORER)
                val id = call.idParam()
                val req = call.receive<RouteRequest>().also { it.validate() }
                checkOwner(Routes, Routes.user, id, me.id, "Recorrido")
                val dto = dbQuery {
                    Routes.update({ Routes.id eq id }) {
                        it[name] = req.name.trim().ifEmpty { "Recorrido" }
                        it[endTime] = req.endTime
                        it[totalSteps] = req.totalSteps
                        it[totalDistanceMeters] = req.totalDistanceMeters
                        it[status] = req.status
                    }
                    if (req.points.isNotEmpty()) insertPoints(id, req.points)
                    Routes.selectAll().where { Routes.id eq id }.single().toRouteDto(pointsOf(id))
                }
                call.respond(dto)
            }
            delete("/{id}") {
                val me = call.requireRole(Role.EXPLORER)
                val id = call.idParam()
                checkOwner(Routes, Routes.user, id, me.id, "Recorrido")
                dbQuery { Routes.deleteWhere { Routes.id eq id } }
                call.respond(HttpStatusCode.NoContent)
            }
        }

        // ---------- Proceso 2: lugares guardados ----------
        route("/places") {
            get {
                val me = call.requireRole(Role.EXPLORER)
                val places = dbQuery {
                    Places.selectAll().where { Places.user eq me.id }
                        .orderBy(Places.createdAt, SortOrder.DESC).map { it.toPlaceDto() }
                }
                call.respond(places)
            }
            post {
                val me = call.requireRole(Role.EXPLORER)
                val req = call.receive<PlaceRequest>().also { it.validate() }
                val dto = dbQuery {
                    val id = Places.insertAndGetId {
                        it[user] = EntityID(me.id, Users)
                        it[name] = req.name.trim()
                        it[note] = req.note.trim()
                        it[latitude] = req.latitude
                        it[longitude] = req.longitude
                        it[photoUrl] = req.photoUrl
                        it[createdAt] = req.createdAt ?: System.currentTimeMillis()
                    }
                    Places.selectAll().where { Places.id eq id }.single().toPlaceDto()
                }
                call.respond(HttpStatusCode.Created, dto)
            }
            put("/{id}") {
                val me = call.requireRole(Role.EXPLORER)
                val id = call.idParam()
                val req = call.receive<PlaceRequest>().also { it.validate() }
                checkOwner(Places, Places.user, id, me.id, "Lugar")
                val dto = dbQuery {
                    Places.update({ Places.id eq id }) {
                        it[name] = req.name.trim()
                        it[note] = req.note.trim()
                        it[latitude] = req.latitude
                        it[longitude] = req.longitude
                        it[photoUrl] = req.photoUrl
                    }
                    Places.selectAll().where { Places.id eq id }.single().toPlaceDto()
                }
                call.respond(dto)
            }
            delete("/{id}") {
                val me = call.requireRole(Role.EXPLORER)
                val id = call.idParam()
                checkOwner(Places, Places.user, id, me.id, "Lugar")
                dbQuery { Places.deleteWhere { Places.id eq id } }
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
