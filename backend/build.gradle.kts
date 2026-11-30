plugins {
    kotlin("jvm") version "2.3.10"
    kotlin("plugin.serialization") version "2.3.10"
    id("io.ktor.plugin") version "3.6.2"
}

group = "com.andara"
version = "1.0.0"

application {
    mainClass.set("com.andara.api.ApplicationKt")
}

ktor {
    fatJar { archiveFileName.set("andara-api.jar") }
}

kotlin { jvmToolchain(17) }

repositories { mavenCentral() }

val exposed = "0.61.0"

dependencies {
    // Ktor (servidor)
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-netty")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("io.ktor:ktor-server-auth")
    implementation("io.ktor:ktor-server-auth-jwt")
    implementation("io.ktor:ktor-server-status-pages")
    implementation("io.ktor:ktor-server-call-logging")
    implementation("io.ktor:ktor-server-swagger")

    // Base de datos
    implementation("org.jetbrains.exposed:exposed-core:$exposed")
    implementation("org.jetbrains.exposed:exposed-jdbc:$exposed")
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("com.zaxxer:HikariCP:7.1.0")

    // Seguridad, push y logs
    implementation("org.mindrot:jbcrypt:0.4")
    implementation("com.google.firebase:firebase-admin:9.12.0")
    implementation("ch.qos.logback:logback-classic:1.6.8")

    // Pruebas: servidor en memoria + H2
    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation("io.ktor:ktor-client-content-negotiation")
    testImplementation("com.h2database:h2:2.5.252")
    testImplementation(kotlin("test"))
}

tasks.test { useJUnitPlatform() }
