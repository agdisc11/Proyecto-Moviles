# Andara — Ingeniería de Requerimientos

**Proyecto integrador · Unidad 4 · MVP**
Walk. Discover. Connect.

| Campo | Valor |
| --- | --- |
| Asignatura | Desarrollo de aplicaciones móviles — Android nativo |
| Enfoque | Compose-First · MVVM · Clean Architecture · SOLID, KISS, YAGNI, DRY |
| Lenguaje | Kotlin |
| Versión | 1.0 · Noviembre 2026 |

---

## 1. Descripción del negocio

**Andara** es una plataforma móvil de **exploración urbana y promoción local** que conecta a dos actores: personas que disfrutan caminar y descubrir su ciudad, y negocios locales que quieren darse a conocer. La propuesta convierte el acto de caminar en una experiencia de descubrimiento: la app registra recorridos GPS y pasos, permite guardar los lugares que se visitan con una fotografía y notifica cuando el usuario se acerca a un lugar guardado o a una oferta de un negocio cercano.

El valor diferencial es doble: para el **Explorer**, gamifica la exploración con métricas personales (pasos, distancia, lugares visitados); para el **Business Partner**, acerca clientes a su establecimiento mediante ofertas geolocalizadas.

### Idea clave
Caminar no solo mueve el cuerpo: **descubre la ciudad y conecta a las personas con los negocios locales**.

---

## 2. Matriz rol-funcionalidad

| Funcionalidad | Explorer | Business Partner |
| --- | :---: | :---: |
| Iniciar / pausar / reanudar / finalizar recorrido GPS | ✅ | — |
| Ver ruta en vivo y pasos en tiempo real | ✅ | — |
| Guardar lugar visitado con foto + ubicación | ✅ | — |
| Recibir alerta de proximidad (lugar / oferta) | ✅ | — |
| Descubrir ofertas y establecimientos en el mapa | ✅ | — |
| Consultar historial y estadísticas personales | ✅ | — |
| Gestionar permisos y perfil | ✅ | ✅ |
| Crear ofertas geolocalizadas con foto del local | — | ✅ |
| Consultar métricas de publicaciones (ofertas y vistas) | — | ✅ |
| Recibir push de ofertas nuevas | ✅ | — |

---

## 3. Procesos de negocio

### Proceso 1 — Gestión de recorridos
**Actor:** Explorer.
**Objetivo:** registrar la actividad de caminata y conocer sus métricas.

**Flujo:**
1. El Explorer concede los permisos de ubicación y actividad física.
2. Desde el Dashboard pulsa **"Iniciar recorrido"** y se abre el **Mapa en vivo**.
3. El sistema activa el GPS (ruta) y el podómetro (pasos) y muestra distancia, pasos y estado en tiempo real.
4. El Explorer puede **pausar** (congela el registro) y **reanudar**.
5. Al **finalizar**, el sistema muestra el **resumen** (distancia, pasos, tiempo) y lo guarda en el historial.
6. El Explorer puede consultarlo en **Historial** y **Estadísticas**.

### Proceso 2 — Guardado de lugares
**Actor:** Explorer.
**Objetivo:** registrar un lugar visitado con evidencia visual.

**Flujo:**
1. El Explorer pulsa **"Guardar lugar"**.
2. El sistema obtiene la **ubicación actual** (GPS puntual).
3. El Explorer **captura una fotografía** con la cámara (CameraX) y opcionalmente añade nombre/nota.
4. Al guardar, el sistema persiste el lugar (Room), **vibra y emite un sonido** de confirmación.
5. El lugar aparece en **Historial** y como marcador en el **mapa de Descubrir**.

### Proceso 3 — Descubrimiento y promoción de ofertas
**Actores:** Business Partner (publica) y Explorer (descubre).
**Objetivo:** descubrir ofertas cercanas y alertar de su proximidad.

**Flujo:**
1. El Business Partner crea una oferta con su ubicación GPS y un radio de aviso; la API la guarda y envía un **push** a los Explorers.
2. El Explorer abre **Descubrir** (o toca el push) y ve ofertas y lugares como marcadores en el mapa.
3. Durante la caminata, el sistema compara la posición GPS con los lugares guardados y las ofertas.
4. Al **entrar en el radio** de un lugar/ofrecida, el sistema dispara una **alerta de proximidad** (vibración + sonido).
5. El Explorer consulta el detalle de la oferta; la API registra la **vista** y el negocio la ve en sus métricas.

---

## 4. Historias de usuario

Formato: **Como** *rol* **quiero** *acción* **para** *beneficio*.

### Proceso 1 — Gestión de recorridos

**US-01 · Iniciar recorrido** *(Must)*
Como Explorer quiero iniciar un recorrido para registrar mi caminata.
- **CA:** al pulsar "Iniciar recorrido" se activan GPS y podómetro; se muestran distancia y pasos en tiempo real.

**US-02 · Pausar/reanudar** *(Must)*
Como Explorer quiero pausar y reanudar un recorrido para detener el registro sin perder el progreso.
- **CA:** al pausar se congelan distancia/pasos; al reanudar continúan desde el mismo punto.

**US-03 · Finalizar y resumen** *(Must)*
Como Explorer quiero finalizar un recorrido y ver un resumen para conocer distancia, pasos y tiempo.
- **CA:** al finalizar se muestra el resumen y se guarda en el historial.

**US-04 · Mapa en vivo** *(Must)*
Como Explorer quiero ver mi ruta en un mapa en vivo para visualizar el trayecto recorrido.
- **CA:** se dibuja una polilínea que crece conforme avanzo.

**US-05 · Historial** *(Should)*
Como Explorer quiero consultar mi historial de recorridos para revisar mi actividad pasada.
- **CA:** lista ordenada con fecha, distancia y pasos de cada recorrido.

**US-06 · Estadísticas** *(Should)*
Como Explorer quiero ver estadísticas acumuladas para conocer mi progreso.
- **CA:** total de recorridos, kilómetros, pasos y lugares guardados.

### Proceso 2 — Guardado de lugares

**US-07 · Guardar lugar con foto** *(Must)*
Como Explorer quiero guardar un lugar visitado con una fotografía para recordarlo.
- **CA:** se captura la foto con la cámara y se asocia al lugar.

**US-08 · Ubicación automática** *(Must)*
Como Explorer quiero que se obtenga mi ubicación al guardar un lugar para asociarla automáticamente.
- **CA:** se registran latitud/longitud usando el GPS puntual.

**US-09 · Confirmación táctil/sonora** *(Must)*
Como Explorer quiero recibir feedback táctil y sonoro al guardar un lugar para confirmar la acción.
- **CA:** al guardar, el dispositivo vibra y emite un tono breve.

**US-10 · Lista y mapa de lugares** *(Should)*
Como Explorer quiero ver mis lugares guardados en una lista y en el mapa para ubicarlos.
- **CA:** los lugares aparecen en Historial y como marcadores en el mapa.

### Proceso 3 — Descubrimiento y promoción de ofertas

**US-11 · Ver ofertas en el mapa** *(Must)*
Como Explorer quiero ver ofertas y establecimientos cercanos en un mapa para descubrirlos.
- **CA:** cada oferta se muestra como marcador con su título.

**US-12 · Alerta de proximidad** *(Must)*
Como Explorer quiero recibir una alerta al acercarme a una oferta o lugar guardado para no perdérmelo.
- **CA:** al entrar en el radio se activa vibración y sonido.

**US-13 · Detalle de oferta** *(Should)*
Como Explorer quiero ver el detalle de una oferta (negocio, descripción, descuento) para decidir visitarla.
- **CA:** al tocar un marcador se muestra la información.

### Transversales

**US-14 · Iniciar sesión** *(Must)*
Como usuario quiero iniciar sesión con correo y contraseña para acceder a mi cuenta.
- **CA:** valida campos y navega a la app; un 401 regresa al login.

**US-15 · Registro** *(Must)*
Como usuario quiero crear una cuenta nueva para usar la app.
- **CA:** formulario con rol (Explorer / Business) contra `POST /auth/register`; errores del servidor visibles (correo duplicado → 409).

**US-16 · Gestión de permisos** *(Must)*
Como usuario quiero gestionar los permisos de ubicación, cámara y actividad física para controlar mi privacidad.
- **CA:** pantalla de permisos con rationale y manejo de rechazo permanente (enlace a Ajustes).

**US-17 · Contacto** *(Should)*
Como usuario quiero enviar una consulta de contacto para resolver dudas.
- **CA:** el formulario se envía a `POST /contact` y hay botones que abren correo, teléfono y WhatsApp con Intents.

### Business Partner (rol 2)

**US-18 · Crear oferta geolocalizada** *(Must)*
Como Business Partner quiero crear ofertas geolocalizadas para promocionar mi negocio.
- **CA:** el formulario valida nombre y título, permite agregar la **foto del local** (`POST /offers/{id}/photo`), usa la ubicación GPS actual y publica con `POST /offers`; la oferta aparece con su foto en "Mis ofertas", en "Cerca de ti" y en el detalle que ven los Explorers.

**US-19 · Métricas de publicaciones** *(Should)*
Como Business Partner quiero consultar métricas de mis publicaciones para medir su alcance.
- **CA:** el dashboard muestra total de ofertas y vistas desde `GET /partner/metrics`, con estados de carga y error con reintento.

**US-20 · Aviso push de ofertas nuevas** *(Must)*
Como Explorer quiero recibir una notificación cuando un negocio publica una oferta para enterarme a tiempo.
- **CA:** el dispositivo se registra en la API al iniciar sesión y se desasocia al cerrarla; al tocar la notificación se abre el detalle de la oferta.

---

## 5. Priorización MoSCoW (alcance del MVP)

| Prioridad | Historias |
| --- | --- |
| **Must** (MVP) | US-01, US-02, US-03, US-04, US-07, US-08, US-09, US-11, US-12, US-14, US-15, US-16, US-18, US-20 |
| **Should** | US-05, US-06, US-10, US-13, US-17, US-19 |
| **Could** | — |
| **Won't** (backlog) | Editar/eliminar ofertas desde la app (la API ya lo permite), subir fotos de lugares al servidor, ranking entre exploradores |

> El **MVP entregado** implementa todas las historias **Must** de ambos roles con datos reales de la API, y las *Should* (historial, estadísticas, detalle, contacto y métricas).

---

## 6. Wireframes (historias Must)

Los wireframes de baja fidelidad y el diseño final de cada pantalla están en el **Reporte de diseño de interfaz** (`docs/reporte_diseno/`, capítulos 3.1 y 4.1):

| Pantalla | Historia |
| --- | --- |
| 1. Login / registro | US-14, US-15 |
| 2. Dashboard (inicio) | US-01 |
| 3. Mapa en vivo | US-01, US-02, US-04 |
| 3b. Resumen de recorrido | US-03 |
| 3c. Detalle de lugar | US-07, US-08 |
| 4. Historial | US-05, US-10 |
| 5. Estadísticas | US-06 |
| 6. Perfil y ajustes | US-16 |
| 7. Permisos y estados | US-16 |
| 8. Mi negocio / Crear oferta | US-18, US-19 |
| 2b. Descubrir mapa | US-11, US-13 |

---

## 7. Requisitos funcionales (obligatorios del proyecto)

- **Pantallas obligatorias:** Login ✅ · Register ✅ · Contáctame ✅.
- **Roles:** mínimo 2 (Explorer ✅ · Business Partner ✅ — dashboard, crear ofertas y métricas).
- **Hardware:** mínimo 3 tipos ✅ (GPS, podómetro, cámara + vibración y sonido).
- **Notificaciones push (FCM):** ✅ proyecto Firebase `andara-30cdd`; registro del dispositivo en la API y envío con Firebase Admin SDK al publicar una oferta.

---

## 8. Requisitos técnicos

| Aspecto | Obligatorio | Estado |
| --- | --- | :---: |
| Arquitectura MVVM | Sí | ✅ |
| Jetpack Compose + Material 3 (sin XML) | Sí | ✅ |
| Navigation Compose | Sí | ✅ |
| ViewModel + StateFlow (`collectAsStateWithLifecycle`) | Sí | ✅ |
| Corrutinas (`viewModelScope`, `suspend`) | Sí | ✅ |
| Retrofit 3 + kotlinx.serialization + interceptor | Sí | ✅ |
| Sesión (DataStore detrás de abstracción) | Sí | ✅ |
| Inyección de dependencias Hilt | Sí | ✅ |
| Room (SQLite) | Sí | ✅ |
| Notificaciones Push (FCM) | Sí | ✅ |
| Hardware | Sí | ✅ |
| Git + GitHub (commits frecuentes) | Sí | ✅ |
| Version Catalog (`libs.versions.toml`) | Sí | ✅ |

---

## 9. Backend y API REST

- **API propia en Ktor** (Kotlin) con PostgreSQL, desplegada en **AWS EC2** con HTTPS (Caddy + Let's Encrypt): `https://98-94-151-191.sslip.io/`.
- Documentación **Swagger/OpenAPI** en `/docs`. Código en `backend/`.
- Autenticación con **JWT**; la app envía `Authorization: Bearer <token>` con un **interceptor de OkHttp**. Cada endpoint protegido valida el rol (**401** sin token, **403** rol incorrecto o recurso ajeno) y los errores responden `{"error":{"code","message"}}`.
- Endpoints: `auth`, `users/me`, `contact`, `devices` y CRUD de `routes` (Proceso 1), `places` (Proceso 2) y `offers` (Proceso 3), más `offers/{id}/views` y `partner/metrics`.
- La app usa **Room como caché**: muestra los datos sin conexión y sincroniza con la API al volver la red.
