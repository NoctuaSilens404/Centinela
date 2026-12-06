package com.noctuasilens.centinela.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    DARK("Oscuro"),
    LIGHT("Claro")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val autoAuditOnResume: Boolean = true,
    val showSplashOnLaunch: Boolean = true
)

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun readSettings(): UserSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)
        val themeMode = ThemeMode.entries.find { it.name == themeName } ?: ThemeMode.DARK
        return UserSettings(
            themeMode = themeMode,
            autoAuditOnResume = prefs.getBoolean(KEY_AUTO_AUDIT_ON_RESUME, true),
            showSplashOnLaunch = prefs.getBoolean(KEY_SHOW_SPLASH, true)
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setAutoAuditOnResume(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_AUDIT_ON_RESUME, enabled).apply()
        _settings.value = _settings.value.copy(autoAuditOnResume = enabled)
    }

    fun setShowSplashOnLaunch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SPLASH, enabled).apply()
        _settings.value = _settings.value.copy(showSplashOnLaunch = enabled)
    }

    fun resetDefaults() {
        prefs.edit().clear().apply()
        _settings.value = UserSettings()
    }

    private companion object {
        const val PREFS_NAME = "centinela_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_AUTO_AUDIT_ON_RESUME = "auto_audit_on_resume"
        const val KEY_SHOW_SPLASH = "show_splash"
    }
}
