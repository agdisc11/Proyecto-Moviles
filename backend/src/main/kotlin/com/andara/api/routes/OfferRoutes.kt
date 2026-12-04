package com.andara.api.routes

import java.util.UUID
import java.io.File
import kotlinx.io.readByteArray
import io.ktor.utils.io.readRemaining
import io.ktor.server.request.receiveMultipart
import io.ktor.http.content.forEachPart
import io.ktor.http.content.PartData
import com.andara.api.db.Devices
import com.andara.api.db.Offers
import com.andara.api.db.Users
import com.andara.api.db.dbQuery
import com.andara.api.error.badRequest
import com.andara.api.error.forbidden
import com.andara.api.error.notFound
import com.andara.api.model.OfferDto
import com.andara.api.model.OfferRequest
import com.andara.api.model.PartnerMetricsDto
import com.andara.api.model.Role
import com.andara.api.push.PushService
import com.andara.api.security.AUTH_JWT
import com.andara.api.security.authUser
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.inList
import org.jetbrains.exposed.sql.SqlExpressionBuilder.plus
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

private fun ResultRow.toOfferDto() = OfferDto(
    id = this[Offers.id].value,
    ownerId = this[Offers.owner].value.toString(),
    businessName = this[Offers.businessName],
    title = this[Offers.title],
    description = this[Offers.description],
    latitude = this[Offers.latitude],
    longitude = this[Offers.longitude],
    radiusMeters = this[Offers.radiusMeters],
    views = this[Offers.views],
    active = this[Offers.active],
    createdAt = this[Offers.createdAt],
    photoUrl = this[Offers.photoUrl],
)

private fun OfferRequest.validate() {
    if (businessName.isBlank() || title.isBlank()) throw badRequest("Nombre del negocio y título son obligatorios")
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) throw badRequest("Coordenadas inválidas")
    if (radiusMeters !in 20.0..5_000.0) throw badRequest("El radio debe estar entre 20 y 5000 metros")
}

private const val MAX_PHOTO_BYTES = 5L * 1024 * 1024

private fun ApplicationCall.offerId(): Long = parameters["id"]?.toLongOrNull() ?: throw badRequest("Id inválido")

/** Devuelve la oferta solo si pertenece al Business Partner del token (si no, 403). */
private suspend fun ownedOffer(id: Long, ownerId: Long): ResultRow = dbQuery {
    val row = Offers.selectAll().where { Offers.id eq id }.singleOrNull() ?: throw notFound("Oferta")
    if (row[Offers.owner].value != ownerId) throw forbidden("La oferta pertenece a otro negocio")
    row
}

fun Route.offerRoutes(push: PushService, uploadsDir: File) {
    val pushScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    authenticate(AUTH_JWT) {
        route("/offers") {
            /** Cualquier rol: ofertas activas para el mapa de Descubrir. */
            get {
                call.authUser()
                val offers = dbQuery {
                    Offers.selectAll().where { Offers.active eq true }
                        .orderBy(Offers.createdAt, SortOrder.DESC).map { it.toOfferDto() }
                }
                call.respond(offers)
            }

            /** Business Partner: sus propias ofertas (activas e inactivas). */
            get("/mine") {
                val me = call.requireRole(Role.BUSINESS_PARTNER)
                val offers = dbQuery {
                    Offers.selectAll().where { Offers.owner eq me.id }
                        .orderBy(Offers.createdAt, SortOrder.DESC).map { it.toOfferDto() }
                }
                call.respond(offers)
            }

            get("/{id}") {
                call.authUser()
                val id = call.offerId()
                val offer = dbQuery { Offers.selectAll().where { Offers.id eq id }.singleOrNull()?.toOfferDto() }
                    ?: throw notFound("Oferta")
                call.respond(offer)
            }

            /** Explorer: registra que vio el detalle (alimenta las métricas del negocio). */
            post("/{id}/views") {
                call.requireRole(Role.EXPLORER)
                val id = call.offerId()
                val updated = dbQuery { Offers.update({ Offers.id eq id }) { it[views] = views + 1 } }
                if (updated == 0) throw notFound("Oferta")
                call.respond(HttpStatusCode.NoContent)
            }

            /** Business Partner publica una oferta → push a los Explorers (evento de negocio). */
            post {
                val me = call.requireRole(Role.BUSINESS_PARTNER)
                val req = call.receive<OfferRequest>().also { it.validate() }
                val (offer, tokens) = dbQuery {
                    val id = Offers.insertAndGetId {
                        it[owner] = EntityID(me.id, Users)
                        it[businessName] = req.businessName.trim()
                        it[title] = req.title.trim()
                        it[description] = req.description.trim()
                        it[latitude] = req.latitude
                        it[longitude] = req.longitude
                        it[radiusMeters] = req.radiusMeters
                        it[active] = req.active
                        it[createdAt] = System.currentTimeMillis()
                    }
                    val offer = Offers.selectAll().where { Offers.id eq id }.single().toOfferDto()
                    val explorerIds = Users.selectAll().where { Users.role eq Role.EXPLORER.name }.map { it[Users.id] }
                    val tokens = Devices.selectAll().where { Devices.user inList explorerIds }.map { it[Devices.token] }
                    offer to tokens
                }
                if (offer.active) {
                    pushScope.launch {
                        val invalid = runCatching {
                            push.send(
                                tokens,
                                title = "Nueva oferta: ${offer.title}",
                                body = "${offer.businessName} · ${offer.description}".take(140),
                                data = mapOf("type" to "offer", "offerId" to offer.id.toString()),
                            )
                        }.getOrDefault(emptyList())
                        if (invalid.isNotEmpty()) dbQuery { Devices.deleteWhere { token inList invalid } }
                    }
                }
                call.respond(HttpStatusCode.Created, offer)
            }

            put("/{id}") {
                val me = call.requireRole(Role.BUSINESS_PARTNER)
                val id = call.offerId()
                val req = call.receive<OfferRequest>().also { it.validate() }
                ownedOffer(id, me.id)
                val offer = dbQuery {
                    Offers.update({ Offers.id eq id }) {
                        it[businessName] = req.businessName.trim()
                        it[title] = req.title.trim()
                        it[description] = req.description.trim()
                        it[latitude] = req.latitude
                        it[longitude] = req.longitude
                        it[radiusMeters] = req.radiusMeters
                        it[active] = req.active
                    }
                    Offers.selectAll().where { Offers.id eq id }.single().toOfferDto()
                }
                call.respond(offer)
            }

            /** Business Partner sube la foto de su local (multipart, campo "photo", JPG/PNG ≤ 5 MB). */
            post("/{id}/photo") {
                val me = call.requireRole(Role.BUSINESS_PARTNER)
                val id = call.offerId()
                val old = ownedOffer(id, me.id)[Offers.photoUrl]
                var saved: String? = null
                call.receiveMultipart(formFieldLimit = MAX_PHOTO_BYTES).forEachPart { part ->
                    if (part is PartData.FileItem && part.name == "photo" && saved == null) {
                        val ext = when (part.contentType?.contentSubtype) {
                            "jpeg", "jpg" -> "jpg"
                            "png" -> "png"
                            else -> throw badRequest("La foto debe ser JPG o PNG")
                        }
                        val bytes = part.provider().readRemaining().readByteArray()
                        if (bytes.isEmpty()) throw badRequest("La foto está vacía")
                        val dir = File(uploadsDir, "offers").apply { mkdirs() }
                        val name = "$id-${UUID.randomUUID().toString().take(8)}.$ext"
                        File(dir, name).writeBytes(bytes)
                        saved = "/uploads/offers/$name"
                    }
                    part.dispose()
                }
                val url = saved ?: throw badRequest("Falta el archivo 'photo'")
                val offer = dbQuery {
                    Offers.update({ Offers.id eq id }) { it[photoUrl] = url }
                    Offers.selectAll().where { Offers.id eq id }.single().toOfferDto()
                }
                old?.let { File(uploadsDir, it.removePrefix("/uploads/")).delete() }
                call.respond(offer)
            }

            delete("/{id}") {
                val me = call.requireRole(Role.BUSINESS_PARTNER)
                val id = call.offerId()
                ownedOffer(id, me.id)
                dbQuery { Offers.deleteWhere { Offers.id eq id } }
                call.respond(HttpStatusCode.NoContent)
            }
        }

        get("/partner/metrics") {
            val me = call.requireRole(Role.BUSINESS_PARTNER)
            val metrics = dbQuery {
                val mine = Offers.selectAll().where { Offers.owner eq me.id }.toList()
                PartnerMetricsDto(
                    totalOffers = mine.size,
                    activeOffers = mine.count { it[Offers.active] },
                    totalViews = mine.sumOf { it[Offers.views] },
                )
            }
            call.respond(metrics)
        }
    }
}
