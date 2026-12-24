package com.tervixa.wavemuzix.utils

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * OEM background execution & dynamic icon compatibility helper for
 * Vivo / OriginOS / FuntouchOS / iQOO and Xiaomi / HyperOS / MIUI devices.
 */
object OemCompatHelper {
    val isVivoOrOriginOs: Boolean
        get() = Build.MANUFACTURER.equals("vivo", ignoreCase = true) ||
            Build.BRAND.equals("iqoo", ignoreCase = true) ||
            Build.DISPLAY.contains("OriginOS", ignoreCase = true) ||
            Build.DISPLAY.contains("Funtouch", ignoreCase = true)

    val isXiaomiOrHyperOs: Boolean
        get() = Build.MANUFACTURER.equals("xiaomi", ignoreCase = true) ||
            Build.BRAND.equals("redmi", ignoreCase = true) ||
            Build.BRAND.equals("poco", ignoreCase = true)

    fun isDynamicIconAliasSafe(): Boolean = !isVivoOrOriginOs && !isXiaomiOrHyperOs

    fun openBackgroundAutostartSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent().setComponent(ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")),
            Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return true
        }
        return false
    }
}
