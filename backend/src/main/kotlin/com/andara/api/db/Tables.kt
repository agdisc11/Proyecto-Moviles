package com.andara.api.db

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.ReferenceOption

/** Esquema de la base de datos. Las fechas se guardan como epoch en milisegundos. */

object Users : LongIdTable("users") {
    val name = varchar("name", 120)
    val email = varchar("email", 160).uniqueIndex()
    val passwordHash = varchar("password_hash", 100)
    val role = varchar("role", 30) // EXPLORER | BUSINESS_PARTNER
    val createdAt = long("created_at")
}

object Devices : LongIdTable("devices") {
    val user = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val token = varchar("token", 512).uniqueIndex()
    val platform = varchar("platform", 20).default("android")
    val updatedAt = long("updated_at")
}

object ContactMessages : LongIdTable("contact_messages") {
    val name = varchar("name", 120)
    val email = varchar("email", 160)
    val subject = varchar("subject", 160)
    val message = text("message")
    val user = optReference("user_id", Users, onDelete = ReferenceOption.SET_NULL)
    val createdAt = long("created_at")
}

/** Proceso 3: ofertas geolocalizadas publicadas por un Business Partner. */
object Offers : LongIdTable("offers") {
    val owner = reference("owner_id", Users, onDelete = ReferenceOption.CASCADE)
    val businessName = varchar("business_name", 120)
    val title = varchar("title", 120)
    val description = text("description")
    val latitude = double("latitude")
    val longitude = double("longitude")
    val radiusMeters = double("radius_meters")
    val views = long("views").default(0)
    /** Ruta pública de la foto del local (p. ej. /uploads/offers/12-ab12.jpg). */
    val photoUrl = varchar("photo_url", 300).nullable()
    val active = bool("active").default(true)
    val createdAt = long("created_at")
}

/** Proceso 1: recorridos del Explorer. */
object Routes : LongIdTable("routes") {
    val user = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 120)
    val startTime = long("start_time")
    val endTime = long("end_time").nullable()
    val totalSteps = integer("total_steps")
    val totalDistanceMeters = double("total_distance_meters")
    val status = varchar("status", 20) // ACTIVE | PAUSED | COMPLETED
}

object RoutePoints : LongIdTable("route_points") {
    val route = reference("route_id", Routes, onDelete = ReferenceOption.CASCADE)
    val latitude = double("latitude")
    val longitude = double("longitude")
    val speedMps = double("speed_mps")
    val timestamp = long("timestamp_millis")
}

/** Proceso 2: lugares guardados por el Explorer. */
object Places : LongIdTable("places") {
    val user = reference("user_id", Users, onDelete = ReferenceOption.CASCADE)
    val name = varchar("name", 120)
    val note = text("note")
    val latitude = double("latitude")
    val longitude = double("longitude")
    val photoUrl = varchar("photo_url", 500).nullable()
    val createdAt = long("created_at")
}

val allTables = arrayOf(Users, Devices, ContactMessages, Offers, Routes, RoutePoints, Places)
