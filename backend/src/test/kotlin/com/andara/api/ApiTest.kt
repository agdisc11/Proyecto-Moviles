package com.andara.api

import io.ktor.http.HttpHeaders
import io.ktor.http.Headers
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.forms.formData
import com.andara.api.config.AppConfig
import com.andara.api.db.DatabaseFactory
import com.andara.api.model.AuthResponse
import com.andara.api.model.OfferDto
import com.andara.api.model.PartnerMetricsDto
import com.andara.api.model.PlaceDto
import com.andara.api.model.RouteDto
import com.andara.api.push.PushService
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Prueba la API completa en memoria (H2 en modo PostgreSQL) con un push falso. */
class ApiTest {

    private class FakePush : PushService {
        val sent = mutableListOf<Pair<List<String>, Map<String, String>>>()
        override fun send(tokens: List<String>, title: String, body: String, data: Map<String, String>): List<String> {
            sent += tokens to data
            return emptyList()
        }
    }

    private val push = FakePush()
    private val config = AppConfig(
        port = 0, dbUrl = "", dbUser = "", dbPassword = "",
        jwtSecret = "secreto-de-pruebas", jwtIssuer = "andara-api", jwtAudience = "andara-app",
        jwtExpiresHours = 1, firebaseCredentials = null,
        uploadsDir = kotlin.io.path.createTempDirectory("andara-uploads").toString(),
    )

    @BeforeTest
    fun setUp() {
        DatabaseFactory.init("jdbc:h2:mem:andara;DB_CLOSE_DELAY=-1;MODE=PostgreSQL", "sa", "", "org.h2.Driver")
    }

    private fun api(block: suspend ApplicationTestBuilder.(HttpClient) -> Unit) = testApplication {
        application { module(config, push) }
        val client = createClient { install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) } }
        block(client)
    }

    private suspend fun HttpClient.register(role: String, name: String = "Test"): AuthResponse {
        val email = "${UUID.randomUUID()}@andara.app"
        val res = post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"$name","email":"$email","password":"secreto123","role":"$role"}""")
        }
        assertEquals(HttpStatusCode.Created, res.status)
        return res.body()
    }

    private suspend fun HttpClient.postJson(path: String, token: String?, json: String): HttpResponse = post(path) {
        token?.let { bearerAuth(it) }
        contentType(ContentType.Application.Json)
        setBody(json)
    }

    private val offerJson = """{"businessName":"Café La Selva","title":"2x1 en latte","description":"Mañanas","latitude":16.75,"longitude":-93.10,"radiusMeters":150}"""

    @Test
    fun `registro, login y perfil`() = api { client ->
        val auth = client.register("EXPLORER", "Sofía")
        val login = client.postJson("/auth/login", null, """{"email":"${auth.user.email}","password":"secreto123"}""")
        assertEquals(HttpStatusCode.OK, login.status)
        val me = client.get("/users/me") { bearerAuth(login.body<AuthResponse>().token) }
        assertEquals(HttpStatusCode.OK, me.status)
        assertTrue(me.bodyAsText().contains("Sofía"))
    }

    @Test
    fun `correo duplicado da 409 y credenciales malas 401 con JSON de error`() = api { client ->
        val auth = client.register("EXPLORER")
        val dup = client.postJson("/auth/register", null, """{"name":"X","email":"${auth.user.email}","password":"secreto123","role":"EXPLORER"}""")
        assertEquals(HttpStatusCode.Conflict, dup.status)
        val bad = client.postJson("/auth/login", null, """{"email":"${auth.user.email}","password":"otra"}""")
        assertEquals(HttpStatusCode.Unauthorized, bad.status)
        assertTrue(bad.bodyAsText().contains("\"code\":\"UNAUTHORIZED\""))
    }

    @Test
    fun `validaciones devuelven 400`() = api { client ->
        val res = client.postJson("/auth/register", null, """{"name":"","email":"no-es-correo","password":"1","role":"EXPLORER"}""")
        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `sin token 401 y rol incorrecto 403`() = api { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/offers").status)
        val explorer = client.register("EXPLORER")
        assertEquals(HttpStatusCode.Forbidden, client.postJson("/offers", explorer.token, offerJson).status)
        val partner = client.register("BUSINESS_PARTNER")
        assertEquals(HttpStatusCode.Forbidden, client.get("/routes") { bearerAuth(partner.token) }.status)
    }

    @Test
    fun `proceso 3 - publicar oferta, push, vista y metricas`() = api { client ->
        val explorer = client.register("EXPLORER")
        client.postJson("/devices", explorer.token, """{"token":"fcm-${UUID.randomUUID()}"}""").also {
            assertEquals(HttpStatusCode.Created, it.status)
        }
        val partner = client.register("BUSINESS_PARTNER")
        val created = client.postJson("/offers", partner.token, offerJson)
        assertEquals(HttpStatusCode.Created, created.status)
        val offer = created.body<OfferDto>()

        val list = client.get("/offers") { bearerAuth(explorer.token) }.body<List<OfferDto>>()
        assertTrue(list.any { it.id == offer.id })
        assertEquals(HttpStatusCode.NoContent, client.post("/offers/${offer.id}/views") { bearerAuth(explorer.token) }.status)

        val metrics = client.get("/partner/metrics") { bearerAuth(partner.token) }.body<PartnerMetricsDto>()
        assertEquals(1, metrics.totalOffers)
        assertEquals(1L, metrics.totalViews)

        Thread.sleep(300) // el push se envía en segundo plano
        assertTrue(push.sent.any { it.second["offerId"] == offer.id.toString() })

        val other = client.register("BUSINESS_PARTNER")
        assertEquals(HttpStatusCode.Forbidden, client.delete("/offers/${offer.id}") { bearerAuth(other.token) }.status)
        assertEquals(HttpStatusCode.NoContent, client.delete("/offers/${offer.id}") { bearerAuth(partner.token) }.status)
    }

    @Test
    fun `proceso 1 - recorrido con puntos y aislamiento entre usuarios`() = api { client ->
        val explorer = client.register("EXPLORER")
        val body = """{"name":"Paseo","startTime":1000,"endTime":61000,"totalSteps":120,"totalDistanceMeters":95.5,"status":"COMPLETED",
            "points":[{"latitude":16.75,"longitude":-93.11,"timestampMillis":1000},{"latitude":16.751,"longitude":-93.111,"timestampMillis":2000}]}"""
        val created = client.postJson("/routes", explorer.token, body)
        assertEquals(HttpStatusCode.Created, created.status)
        val route = created.body<RouteDto>()
        assertEquals(2, route.points?.size)

        val list = client.get("/routes") { bearerAuth(explorer.token) }.body<List<RouteDto>>()
        assertEquals(1, list.size)
        val intruder = client.register("EXPLORER")
        assertEquals(HttpStatusCode.Forbidden, client.get("/routes/${route.id}") { bearerAuth(intruder.token) }.status)
    }

    @Test
    fun `proceso 2 - guardar y borrar lugar`() = api { client ->
        val explorer = client.register("EXPLORER")
        val created = client.postJson("/places", explorer.token, """{"name":"Parque de la Marimba","latitude":16.7529,"longitude":-93.1156}""")
        assertEquals(HttpStatusCode.Created, created.status)
        val place = created.body<PlaceDto>()
        assertEquals(1, client.get("/places") { bearerAuth(explorer.token) }.body<List<PlaceDto>>().size)
        assertEquals(HttpStatusCode.NoContent, client.delete("/places/${place.id}") { bearerAuth(explorer.token) }.status)
    }

    @Test
    fun `foto de oferta - subir y servir`() = api { client ->
        val partner = client.register("BUSINESS_PARTNER")
        val offer = client.postJson("/offers", partner.token, offerJson).body<OfferDto>()
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 1, 2, 3)
        val res = client.submitFormWithBinaryData(
            url = "/offers/${offer.id}/photo",
            formData = formData {
                append("photo", png, Headers.build {
                    append(HttpHeaders.ContentType, "image/png")
                    append(HttpHeaders.ContentDisposition, "filename=\"local.png\"")
                })
            },
        ) { bearerAuth(partner.token) }
        assertEquals(HttpStatusCode.OK, res.status)
        val url = res.body<OfferDto>().photoUrl!!
        assertTrue(url.startsWith("/uploads/offers/"))
        assertEquals(HttpStatusCode.OK, client.get(url).status)

        val explorer = client.register("EXPLORER")
        val forbidden = client.submitFormWithBinaryData("/offers/${offer.id}/photo", formData { append("photo", png) }) { bearerAuth(explorer.token) }
        assertEquals(HttpStatusCode.Forbidden, forbidden.status)
    }

    @Test
    fun `contacto sin sesion`() = api { client ->
        assertEquals(HttpStatusCode.Created, client.postJson("/contact", null, """{"name":"Ana","email":"ana@x.com","message":"Hola"}""").status)
        assertEquals(HttpStatusCode.BadRequest, client.postJson("/contact", null, """{"name":"","email":"","message":""}""").status)
    }
}
