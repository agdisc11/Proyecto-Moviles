package com.upchiapas.kt_demohilt.core.permissions

import androidx.lifecycle.compose.LifecycleResumeEffect
import android.provider.Settings
import android.net.Uri
import android.content.Intent
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Facade de permisos en runtime consumible desde Compose.
 *
 * Uso típico:
 * ```
 * val permissions = rememberPermissionRequester()
 * if (!permissions.areGranted(AppPermissions.location)) {
 *     permissions.request(AppPermissions.location)
 * }
 * ```
 * El estado se actualiza de forma reactiva (MutableState), por lo que cualquier
 * `if` que lea [grants] se recompone al cambiar el resultado.
 */
@Stable
class PermissionRequester internal constructor(
    private val context: Context,
    private val grantsState: MutableState<Map<String, Boolean>>,
    private val deniedForeverState: MutableState<Set<String>>,
    private val launchRequest: (Array<String>) -> Unit,
) {
    /** Permisos rechazados con "No volver a preguntar": solo se activan desde Ajustes. */
    val deniedForever: Set<String> get() = deniedForeverState.value

    /** Abre la pantalla de Ajustes de la app para conceder permisos bloqueados. */
    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** Mapa permiso -> concedido. Reactivo. */
    val grants: Map<String, Boolean> get() = grantsState.value

    fun isGranted(permission: String): Boolean = grantsState.value[permission] == true

    fun areGranted(permissions: Array<String>): Boolean =
        permissions.all { grantsState.value[it] == true }

    /** Solicita únicamente los permisos que aún no han sido concedidos. */
    fun request(permissions: Array<String>) {
        val pending = permissions.filterNot { grantsState.value[it] == true }
        if (pending.isNotEmpty()) launchRequest(pending.toTypedArray())
    }

    /** true si conviene mostrar un rationale antes de volver a pedir el permiso. */
    fun shouldShowRationale(permission: String): Boolean {
        val activity = context as? Activity ?: return false
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    /** Relee el estado real (p. ej. al volver de Ajustes del sistema). */
    fun refresh() {
        grantsState.value = readGrants(context)
        deniedForeverState.value = deniedForeverState.value.filterNot { grantsState.value[it] == true }.toSet()
    }
}

private fun readGrants(context: Context): Map<String, Boolean> =
    AppPermissions.all.associateWith { permission ->
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

/**
 * Crea y recuerda un [PermissionRequester] ligado al ciclo de vida del composable.
 * El lanzador de `RequestMultiplePermissions` sincroniza el estado al responder.
 */
@Composable
fun rememberPermissionRequester(): PermissionRequester {
    val context = LocalContext.current

    // Fuente de verdad compartida: se actualiza tanto al crear como al responder.
    val grantsState = remember(context) { mutableStateOf(readGrants(context)) }
    val deniedForeverState = remember(context) { mutableStateOf(emptySet<String>()) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        grantsState.value = grantsState.value + result
        // Rechazado y sin rationale tras pedirlo = rechazo permanente ("No volver a preguntar").
        val activity = context as? Activity
        val blocked = result.filter { (permission, granted) ->
            !granted && activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }.keys
        deniedForeverState.value = (deniedForeverState.value + blocked).filterNot { grantsState.value[it] == true }.toSet()
    }

    val requester = remember(context, grantsState) {
        PermissionRequester(
            context = context,
            grantsState = grantsState,
            deniedForeverState = deniedForeverState,
            launchRequest = { permissions -> launcher.launch(permissions) },
        )
    }

    // Al volver de Ajustes se relee el estado real de los permisos.
    LifecycleResumeEffect(requester) {
        requester.refresh()
        onPauseOrDispose { }
    }
    return requester
}
