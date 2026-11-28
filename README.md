# Andara — Walk. Discover. Connect.

Plataforma móvil de **exploración urbana y promoción local** para Android nativo. Andara invita a caminar, registrar recorridos GPS, guardar los lugares que descubres con una foto y encontrar ofertas y establecimientos cercanos.

> **Proyecto integrador — Unidad 4 (MVP)** · Kotlin · Jetpack Compose · MVVM · Clean Architecture · Hilt

---

## 📱 Roles

| Rol | Descripción |
| --- | --- |
| **Explorer** | Camina, registra recorridos GPS con pasos, guarda lugares visitados con foto y descubre ofertas/establecimientos cercanos. |
| **Business Partner** | Promociona su establecimiento, crea ofertas geolocalizadas y consulta métricas (alcance previsto; entidad `Offer` ya modelada). |

---

## ✨ Funcionalidades del MVP (Explorer)

- **Login** y pantalla de **Permisos** (ubicación, cámara, actividad física).
- **Dashboard** con pasos del día y acceso a todos los módulos.
- **Recorrido en vivo**: iniciar / pausar / reanudar / finalizar, con ruta GPS (polilínea), distancia y pasos en tiempo real.
- **Guardar lugar**: cámara (CameraX) + ubicación puntual + foto, con feedback táctil y sonoro.
- **Alerta de proximidad** a lugares guardados y ofertas (vibración + sonido).
- **Descubrir**: mapa (osmdroid / OpenStreetMap) con ofertas y lugares.
- **Historial** y **Estadísticas** persistidos con Room.
- **Perfil y ajustes** con gestión de permisos.

---

## 🛠️ Hardware integrado (3+ tipos)

| Hardware | Patrón | Capa |
| --- | --- | --- |
| **GPS** (`FusedLocationProviderClient`) | `callbackFlow` + `shareIn` (flujo continuo) y `suspendCancellableCoroutine` (ubicación puntual) | `core/hardware/location` |
| **Podómetro** (`SensorManager`) | `callbackFlow` + `trySend` + `awaitClose` | `core/hardware/sensor` |
| **Cámara** (CameraX `takePicture`) | `suspendCancellableCoroutine` + `OnImageSavedCallback` | `core/hardware/camera` |
| **Vibración** (`Vibrator`/`VibratorManager`) | `suspend` + `try/finally` | `core/hardware/actuator` |
| **Sonido** (`ToneGenerator`) | `suspend` + `try/finally` (libera recurso) | `core/hardware/actuator` |

El acceso al hardware vive en la capa de datos y se consume desde `ExplorerRepositoryImpl`; **nunca** desde `domain` ni directamente desde Compose/ViewModel.

---

## 🏗️ Arquitectura

MVVM + Clean Architecture + Hilt:

```
app/src/main/java/com/upchiapas/kt_demohilt/
├── core/
│   ├── di/            # Módulos Hilt (@Binds / @Provides)
│   ├── hardware/      # DataSources y actuadores (location, sensor, camera, actuator)
│   ├── map/           # Wrapper de osmdroid para Compose
│   ├── permissions/   # Permisos en runtime (Compose)
│   └── navigation/    # Rutas + NavHost
├── features/explorer/
│   ├── data/          # Room (entidades, DAOs, DB, mappers) + RepositoryImpl
│   ├── domain/        # entidades, repositorio (interfaz), casos de uso
│   ├── presentation/  # viewmodels + screens + components
│   └── di/            # módulos de la feature
└── ui/theme/          # Tema Andara (paleta botanical-lilac)
```

- Composables **sin lógica**, observan `StateFlow` con `collectAsStateWithLifecycle()`.
- `UiState` inmutable + `MutableStateFlow` privado.
- Los ViewModels consumen **solo casos de uso**; las interfaces de repositorio viven en `domain` y sus implementaciones en `data`.

---

## ⚙️ Stack técnico

| Aspecto | Tecnología |
| --- | --- |
| UI | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose |
| DI | Hilt (+ KSP) |
| Persistencia | Room (SQLite) |
| Red | Retrofit 3 + Gson (preparado para backend propio con interceptor) |
| Mapa | osmdroid (OpenStreetMap) |
| Cámara | CameraX |
| Ubicación | Play Services Location |
| Async | Coroutines + Flow (`StateFlow`, `callbackFlow`, `shareIn`) |
| Build | Version Catalog (`libs.versions.toml`) |

---

## ▶️ Cómo ejecutar

1. Abre el proyecto en Android Studio (JDK 21, SDK 37, `minSdk 26`).
2. Sincroniza Gradle (descarga CameraX, Play Services, Room y osmdroid).
3. Ejecuta en un emulador/dispositivo con **Play Services** y sensores.
4. Flujo: *Login → Permisos (conceder) → Dashboard → Mapa en vivo / Guardar lugar / Descubrir / Historial / Estadísticas*.

```bash
# Compilar APK de depuración
./gradlew :app:assembleDebug
# APK resultante: app/build/outputs/apk/debug/app-debug.apk
```

### API REST

- **URL**: `https://api.andara.example.com` *(pendiente de despliegue — el MVP actual persiste en Room local y usa ofertas seed; Retrofit 3 ya está configurado para conectarse con un interceptor `Authorization: Bearer <token>`).*
- Endpoints mínimos previstos: `auth`, `users/me`, `contact`, `devices`, y CRUD de recorridos/lugares/ofertas.

---

## ✅ Pruebas

```bash
# Unitarias + Robolectric (JVM)
./gradlew :app:testDebugUnitTest

# Instrumentadas (emulador/dispositivo)
./gradlew :app:connectedDebugAndroidTest
```

Cobertura:
- Caso de uso (`StartRouteUseCase`) con **fake** del repositorio.
- ViewModel (`DashboardViewModel`) con fakes.
- `SensorDataSource` (Robolectric + `ShadowSensorManager`).
- `LocationDataSource.getCurrentLocation()` (Robolectric + Mockito).
- Mappers Room↔dominio y cálculo de distancia (Haversine).

---

## 🖼️ Diseño

El diseño visual sigue el **Andara Design System** (paleta *Iris Shadow / Soft Lilac / Sage Bloom / Olive Field / Forest Silence*, tipografía *Plus Jakarta Sans*, radios 24 px). Los wireframes de referencia están en `docs/` y en los stickers HTML generados con Stitch.
