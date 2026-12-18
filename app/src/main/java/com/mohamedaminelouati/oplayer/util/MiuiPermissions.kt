package com.mohamedaminelouati.oplayer.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** Utilidades de permisos especiales de MIUI para la pantalla de bloqueo. */
object MiuiPermissions {

    fun isMiui(): Boolean =
        Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) ||
            (Build.VERSION.INCREMENTAL?.contains("MIUI", ignoreCase = true) == true)

    fun openLockScreenPermissionSettings(context: Context) {
        val candidates = listOf(
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.PermissionsEditorActivity",
                )
                putExtra("extra_pkgname", context.packageName)
                putExtra("miui.intent.extra.PACKAGE_NAME", context.packageName)
                putExtra("android.intent.extra.PACKAGE_NAME", context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
        for (intent in candidates) {
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }
}
