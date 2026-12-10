package com.noctuasilens.centinela.core.rewards

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppIconOption(
    val aliasSuffix: String,
    val title: String,
    val description: String
) {
    DEFAULT(
        aliasSuffix = ".LauncherDefault",
        title = "Centinela Oficial",
        description = "Escudo y búho en azul cian sobre marino profundo."
    ),
    GOLD(
        aliasSuffix = ".LauncherGold",
        title = "Centinela Gold",
        description = "Emblema exclusivo en dorado Noctua sobre grafito."
    ),
    DISCREET(
        aliasSuffix = ".LauncherDiscreet",
        title = "Modo Discreto (Notas)",
        description = "Camufla el ícono y el nombre como 'Notas' para privacidad física."
    )
}

object AppIconManager {

    fun getCurrentIcon(context: Context): AppIconOption {
        val pm = context.packageManager
        for (option in AppIconOption.entries) {
            val component = ComponentName(context.packageName, "${context.packageName}${option.aliasSuffix}")
            val state = pm.getComponentEnabledSetting(component)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return option
            }
        }
        return AppIconOption.DEFAULT
    }

    fun applyIcon(context: Context, selected: AppIconOption) {
        val pm = context.packageManager
        for (option in AppIconOption.entries) {
            val component = ComponentName(context.packageName, "${context.packageName}${option.aliasSuffix}")
            val newState = if (option == selected) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                component,
                newState,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
