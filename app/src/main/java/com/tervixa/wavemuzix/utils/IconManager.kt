package com.tervixa.wavemuzix.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.tervixa.wavemuzix.data.SettingsManager

/**
 * IconManager handles switching between 5 selectable launcher icons
 * (Liquid Glass, Classic Light, Classic Dark, Minimalism Light, Minimalism Dark)
 * or automatic Light/Dark theme following.
 */
object IconManager {
    val ICON_OPTIONS = listOf(
        "Auto (Follow Theme)",
        "Liquid Glass",
        "Old School",
        "Classic Light",
        "Classic Dark",
        "Minimalism Light",
        "Minimalism Dark",
        "Pixel",
    )

    private val aliasMap = mapOf(
        "Classic Light" to "MainActivityLight",
        "Classic Dark" to "MainActivityDark",
        "Liquid Glass" to "MainActivityLiquidGlass",
        "Old School" to "MainActivityOldSchool",
        "Minimalism Light" to "MainActivityMinimalLight",
        "Minimalism Dark" to "MainActivityMinimalDark",
        "Pixel" to "MainActivityPixel",
    )

    fun applySelectedIcon(context: Context, iconStyle: String, themeMode: String = "System") {
        val packageManager = context.packageManager
        val packageName = context.packageName

        val targetAliasName = aliasMap[iconStyle] ?: run {
            val isDarkMode = when (themeMode) {
                "Dark", "AMOLED" -> true
                "Light" -> false
                else -> {
                    val uiMode = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                    uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
                }
            }
            if (isDarkMode) "MainActivityDark" else "MainActivityLight"
        }

        try {
            val targetComponent = ComponentName(packageName, "$packageName.$targetAliasName")
            if (packageManager.getComponentEnabledSetting(targetComponent) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                packageManager.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }

            aliasMap.values.filter { it != targetAliasName }.forEach { other ->
                val comp = ComponentName(packageName, "$packageName.$other")
                if (packageManager.getComponentEnabledSetting(comp) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                    packageManager.setComponentEnabledSetting(
                        comp,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP,
                    )
                }
            }
        } catch (_: Throwable) {
            // OEM launchers (MIUI/HyperOS) may reject dynamic alias switches; never crash.
        }
    }

    fun updateIcon(context: Context, themeMode: String) {
        val style = SettingsManager(context).appIconStyle
        applySelectedIcon(context, style, themeMode)
    }
}
