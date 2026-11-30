package com.andara.api.error

import com.andara.api.model.ErrorBody
import com.andara.api.model.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import org.slf4j.LoggerFactory

/** Error de negocio que se traduce a un código HTTP y un JSON uniforme. */
class ApiException(val status: HttpStatusCode, val code: String, override val message: String) : RuntimeException(message)

fun badRequest(message: String) = ApiException(HttpStatusCode.BadRequest, "BAD_REQUEST", message)
fun unauthorized(message: String = "Token inválido o expirado") = ApiException(HttpStatusCode.Unauthorized, "UNAUTHORIZED", message)
fun forbidden(message: String = "No tienes permiso para esta acción") = ApiException(HttpStatusCode.Forbidden, "FORBIDDEN", message)
fun notFound(what: String) = ApiException(HttpStatusCode.NotFound, "NOT_FOUND", "$what no encontrado")
fun conflict(message: String) = ApiException(HttpStatusCode.Conflict, "CONFLICT", message)

fun errorResponse(code: String, message: String) = ErrorResponse(ErrorBody(code, message))

fun Application.configureErrors() {
    val log = LoggerFactory.getLogger("Errors")
    install(StatusPages) {
        exception<ApiException> { call, e -> call.respond(e.status, errorResponse(e.code, e.message)) }
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, errorResponse("BAD_REQUEST", "El cuerpo de la petición no es válido"))
        }
        exception<Throwable> { call, e ->
            log.error("Error no controlado", e)
            call.respond(HttpStatusCode.InternalServerError, errorResponse("INTERNAL", "Error interno del servidor"))
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(status, errorResponse("NOT_FOUND", "Recurso no encontrado"))
        }
    }
}
