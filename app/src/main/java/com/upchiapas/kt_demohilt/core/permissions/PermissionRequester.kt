package com.upchiapas.kt_demohilt.core.permissions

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
    private val launchRequest: (Array<String>) -> Unit,
) {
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

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result -> grantsState.value = grantsState.value + result }

    return remember(context, grantsState) {
        PermissionRequester(
            context = context,
            grantsState = grantsState,
            launchRequest = { permissions -> launcher.launch(permissions) },
        )
    }
}
