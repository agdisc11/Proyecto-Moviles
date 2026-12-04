# Andara — Walk. Discover. Connect.

Plataforma móvil de **exploración urbana y promoción local** para Android nativo. Andara invita a caminar, registrar recorridos GPS, guardar los lugares que descubres con una foto y encontrar ofertas y establecimientos cercanos.

> **Proyecto integrador — Unidad 4 (MVP)** · Kotlin · Jetpack Compose · MVVM · Clean Architecture · Hilt

---

## 📱 Roles

| Rol | Funcionalidades |
| --- | --- |
| **Explorer** | Recorridos GPS con pasos, guardar lugares con foto, alertas de proximidad, descubrir ofertas, historial y estadísticas. |
| **Business Partner** | Dashboard de negocio, crear ofertas geolocalizadas y consultar métricas de publicaciones. |

> El rol se elige al **crear la cuenta** y lo guarda la API: al iniciar sesión, cada rol entra a sus propias pantallas.

---

## ✨ Funcionalidades

### Autenticación y sesión
- **Login** y **Register** con validación en el ViewModel y errores del servidor visibles en la UI.
- Sesión persistida en **DataStore** detrás de una abstracción (`SessionManager`), con **token** que viaja en `Authorization: Bearer <token>` mediante un **interceptor de OkHttp**.
- **Logout** que limpia la sesión y redirige a Login (sin volver con Atrás); un **401** cierra la sesión y regresa al Login.
- **Navegación por rol**: Explorer → Dashboard, Business Partner → Dashboard de negocio.

### Explorer
- Dashboard con pasos del día.
- **Recorrido en vivo** (iniciar / pausar / reanudar / finalizar) con ruta GPS y pasos.
- **Guardar lugar** con cámara + ubicación + feedback táctil/sonoro.
- **Alerta de proximidad** a lugares y ofertas.
- **Descubrir** (mapa), **Historial** y **Estadísticas**.

### Business Partner
- **Dashboard** con métricas reales de la API (ofertas y vistas) y listado de ofertas.
- **Crear oferta** geolocalizada con la **foto del local** (selector de fotos del sistema) y la ubicación GPS actual; al publicarla, la API envía un push a los Explorers. La foto se muestra en el detalle y en las tarjetas de ofertas.

### Datos y modo sin conexión
- Ofertas, recorridos y lugares se guardan en la **API**; **Room** funciona como caché: las pantallas muestran los datos guardados sin conexión y se sincronizan al volver la red (`NetworkMonitor`).
- Estados de **carga, vacío y error con reintento** en Descubrir y en el dashboard del negocio.

### Contáctame
- Formulario que envía el mensaje a la API y botones para abrir **correo / teléfono / WhatsApp** con Intents.

### Notificaciones push (FCM)
- Proyecto Firebase `andara-30cdd`; el dispositivo se registra en la API (`POST /devices`) al iniciar sesión y se desasocia (`DELETE /devices/{token}`) al cerrarla.
- Canal propio, permiso `POST_NOTIFICATIONS` pedido en la pantalla de permisos (Android 13+), y al tocar la notificación se abre el **detalle de la oferta**.
- El backend envía el push con **Firebase Admin SDK** cuando un negocio publica una oferta. La cuenta de servicio vive solo en el servidor.

---

## 🛠️ Hardware integrado (5 tipos)

| Hardware | Patrón | Capa |
| --- | --- | --- |
| **GPS** (`FusedLocationProviderClient`) | `callbackFlow` + `shareIn` y `suspendCancellableCoroutine` | `core/hardware/location` |
| **Podómetro** (`SensorManager`) | `callbackFlow` + `trySend` + `awaitClose` | `core/hardware/sensor` |
| **Cámara** (CameraX) | `suspendCancellableCoroutine` + `OnImageSavedCallback` | `core/hardware/camera` |
| **Vibración** | `suspend` + `try/finally` | `core/hardware/actuator` |
| **Sonido** (`ToneGenerator`) | `suspend` + `try/finally` | `core/hardware/actuator` |

---

## 🏗️ Arquitectura

MVVM + Clean Architecture + Hilt:

```
app/src/main/java/com/upchiapas/kt_demohilt/
├── core/
│   ├── di/            # Hilt (@Binds/@Provides), OkHttp, Retrofit, scope
│   ├── hardware/      # GPS, sensor, cámara, actuadores
│   ├── network/       # interceptor de auth, config de API
│   ├── session/       # SessionManager (DataStore)
│   ├── notifications/ # FCM service + canal
│   ├── map/           # osmdroid
│   ├── permissions/   # permisos runtime
│   └── navigation/    # rutas + NavHost
├── features/
│   ├── auth/          # login/register/sesión
│   ├── explorer/      # recorridos, lugares, ofertas, proximidad
│   ├── contact/       # contáctame
│   └── businesspartner/  # dashboard + crear ofertas + métricas
└── ui/theme/          # tema Andara
```

- Composables **sin lógica**, `StateFlow` observado con `collectAsStateWithLifecycle`, `UiState` inmutable y `MutableStateFlow` privado.
- ViewModels consumen **solo casos de uso**; interfaces de repositorio en `domain`, implementaciones en `data`.
- DTOs `@Serializable` que no salen de `data` (mappers hacia dominio).

---

## ⚙️ Stack técnico

| Aspecto | Tecnología |
| --- | --- |
| UI / Navegación | Compose + Material 3 / Navigation Compose |
| DI | Hilt (+ KSP) |
| Red | Retrofit 3 + **kotlinx.serialization** + OkHttp + interceptor |
| Persistencia | Room + **DataStore** |
| Mapa | osmdroid (OpenStreetMap) |
| Cámara / Ubicación | CameraX / Play Services Location |
| Notificaciones | Firebase Cloud Messaging |
| Async | Coroutines + Flow |
| Build | Version Catalog (`libs.versions.toml`) |

---

## ▶️ Cómo ejecutar

1. Abre el proyecto en Android Studio (JDK 21, SDK 37, `minSdk 26`).
2. Sincroniza Gradle.
3. Ejecuta en un emulador/dispositivo con Play Services y crea una cuenta (Explorer o Business).

```bash
./gradlew :app:assembleDebug     # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest          # unitarias + Robolectric
./gradlew :app:connectedDebugAndroidTest  # instrumentadas
```

### API REST

API propia en **Ktor** (carpeta [`backend/`](backend/README.md)), desplegada en **AWS EC2** con PostgreSQL y HTTPS.

- **URL**: `https://98-94-151-191.sslip.io/` (configurable en `core/network/ApiConfig.kt`).
- **Documentación Swagger**: https://98-94-151-191.sslip.io/docs
- JWT con autorización por rol en cada endpoint (401 sin token, 403 con rol incorrecto o recurso ajeno).
- Endpoints: `auth/register`, `auth/login`, `users/me`, `contact`, `devices`, CRUD de `offers` (Proceso 3), `routes` (Proceso 1) y `places` (Proceso 2), `offers/{id}/photo` (foto del local, multipart), `offers/{id}/views` y `partner/metrics`.

---

## ✅ Pruebas

13 pruebas en verde (casos de uso con fakes, ViewModel, hardware con Robolectric, mappers y Haversine):

| Suite | Tipo |
| --- | --- |
| `LoginUseCaseTest`, `StartRouteUseCaseTest` | casos de uso (fakes) |
| `DashboardViewModelTest` | ViewModel (fakes) |
| `SensorDataSourceImplTest` | Robolectric |
| `LocationDataSourceImplTest` | Robolectric + Mockito |
| `LocalMappersTest`, `GeoPointTest` | lógica pura |

---

## 🖼️ Diseño

Diseño basado en el **Andara Design System** (paleta *Iris Shadow / Soft Lilac / Sage Bloom / Olive Field / Forest Silence*, radios 24 px). Wireframes de referencia en `docs/` y stickers HTML de Stitch.
