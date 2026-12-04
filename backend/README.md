# Andara API (Ktor)

API REST propia de Andara: Kotlin + Ktor 3, PostgreSQL (Exposed), JWT con roles, Swagger y Firebase Admin SDK.

- **Producción**: https://98-94-151-191.sslip.io (AWS EC2 `andara-api`, IP elástica 98.94.151.191)
- **Swagger**: https://98-94-151-191.sslip.io/docs
- **Salud**: `GET /health`

## Estructura

```
src/main/kotlin/com/andara/api/
├── Application.kt        # arranque, plugins y rutas
├── config/AppConfig.kt   # variables de entorno
├── db/                   # tablas (Exposed) y conexión (HikariCP)
├── model/Dtos.kt         # contratos JSON (mismos nombres que la app)
├── security/Security.kt  # JWT, BCrypt, requireRole (401/403)
├── error/Errors.kt       # errores JSON uniformes {"error":{"code","message"}}
├── push/PushService.kt   # Firebase Admin SDK (o log si no hay credenciales)
└── routes/               # auth, contacto, dispositivos, ofertas, recorridos, lugares
src/main/resources/openapi/documentation.yaml   # Swagger
deploy/                   # Dockerfile, docker-compose (API + Postgres + Caddy HTTPS)
```

## Endpoints

| Método | Ruta | Rol | Proceso |
| --- | --- | --- | --- |
| POST | `/auth/register`, `/auth/login` | público | Auth |
| GET | `/users/me` | cualquiera | Auth |
| POST | `/contact` | público (token opcional) | Contáctame |
| POST / DELETE | `/devices`, `/devices/{token}` | cualquiera | Push |
| GET | `/offers`, `/offers/{id}` | cualquiera | 3 |
| POST / PUT / DELETE | `/offers`, `/offers/{id}` | BUSINESS_PARTNER (dueño) | 3 |
| GET | `/offers/mine`, `/partner/metrics` | BUSINESS_PARTNER | 3 |
| POST | `/offers/{id}/photo` | BUSINESS_PARTNER (dueño), multipart JPG/PNG ≤ 5 MB | 3 |
| POST | `/offers/{id}/views` | EXPLORER | 3 |
| GET / POST / PUT / DELETE | `/routes`, `/routes/{id}` | EXPLORER (dueño) | 1 |
| GET / POST / PUT / DELETE | `/places`, `/places/{id}` | EXPLORER (dueño) | 2 |

Evento de negocio con push: al publicar una oferta (`POST /offers`) se notifica a los dispositivos de los Explorers con `data = {type: "offer", offerId}`; la app abre el detalle de esa oferta.

## Ejecutar y probar

```bash
./gradlew test          # 9 pruebas de integración (H2 en memoria, push falso)
./gradlew buildFatJar   # build/libs/andara-api.jar
```

## Desplegar / actualizar en EC2

```bash
./gradlew buildFatJar
scp -i labsuser.pem build/libs/andara-api.jar deploy/Dockerfile deploy/docker-compose.yml deploy/Caddyfile ubuntu@98.94.151.191:~/andara/
ssh -i labsuser.pem ubuntu@98.94.151.191 "cd ~/andara && sudo docker compose up -d --build"
```

El archivo `~/andara/.env` del servidor (ver `deploy/.env.example`) guarda el secreto JWT y la contraseña de la base; nunca se sube a Git. Para activar el push, coloca el JSON de la cuenta de servicio en `~/andara/secrets/firebase.json` y pon `FIREBASE_CREDENTIALS=/secrets/firebase.json` en `.env`.

> **AWS Academy:** al terminar la sesión del laboratorio la instancia se detiene. Al volver a iniciarlo, enciende `andara-api` desde la consola de EC2; la IP elástica y los contenedores (`restart: unless-stopped`) vuelven solos.
