package com.noctuasilens.centinela.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(
    val label: String,
    val requiredRankLevel: Int = 1
) {
    SYSTEM("Sistema", 1),
    DARK("Oscuro", 1),
    LIGHT("Claro", 1),
    AMOLED("AMOLED Puro", 2),
    TERMINAL("Terminal", 3),
    NOCTUA_GOLD("Noctua Gold", 4),
    PLATINUM("Platino", 5);

    val isProTheme: Boolean
        get() = requiredRankLevel > 1
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val autoAuditOnResume: Boolean = true,
    val showSplashOnLaunch: Boolean = true,
    val hasCompletedOnboarding: Boolean = false
)

data class UserProgress(
    val highestRankLevel: Int = 1,
    val bestSecurityScore: Int = 0,
    val lastAuditTimestamp: Long = 0L,
    val auditDaysCount: Int = 0
)

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _progress = MutableStateFlow(readProgress())
    val progress: StateFlow<UserProgress> = _progress.asStateFlow()

    private fun readSettings(): UserSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)
        val themeMode = ThemeMode.entries.find { it.name == themeName } ?: ThemeMode.DARK
        return UserSettings(
            themeMode = themeMode,
            autoAuditOnResume = prefs.getBoolean(KEY_AUTO_AUDIT_ON_RESUME, true),
            showSplashOnLaunch = prefs.getBoolean(KEY_SHOW_SPLASH, true),
            hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        )
    }

    private fun readProgress(): UserProgress {
        val days = prefs.getStringSet(KEY_AUDIT_DAYS, emptySet()) ?: emptySet()
        return UserProgress(
            highestRankLevel = prefs.getInt(KEY_HIGHEST_RANK, 1),
            bestSecurityScore = prefs.getInt(KEY_BEST_SCORE, 0),
            lastAuditTimestamp = prefs.getLong(KEY_LAST_AUDIT, 0L),
            auditDaysCount = days.size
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

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _settings.value = _settings.value.copy(hasCompletedOnboarding = true)
    }

    fun recordAuditResult(rankLevel: Int, securityScore: Int, timestamp: Long) {
        val current = _progress.value
        val newHighest = maxOf(current.highestRankLevel, rankLevel)
        val newBest = maxOf(current.bestSecurityScore, securityScore)
        val todayKey = java.time.LocalDate.now().toString()
        val updatedDays = (prefs.getStringSet(KEY_AUDIT_DAYS, emptySet()) ?: emptySet()) + todayKey

        prefs.edit()
            .putInt(KEY_HIGHEST_RANK, newHighest)
            .putInt(KEY_BEST_SCORE, newBest)
            .putLong(KEY_LAST_AUDIT, timestamp)
            .putStringSet(KEY_AUDIT_DAYS, updatedDays)
            .apply()
        _progress.value = UserProgress(
            highestRankLevel = newHighest,
            bestSecurityScore = newBest,
            lastAuditTimestamp = timestamp,
            auditDaysCount = updatedDays.size
        )
    }

    fun resetDefaults() {
        prefs.edit()
            .remove(KEY_THEME_MODE)
            .remove(KEY_AUTO_AUDIT_ON_RESUME)
            .remove(KEY_SHOW_SPLASH)
            .apply()
        _settings.value = UserSettings()
    }

    private companion object {
        const val PREFS_NAME = "centinela_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_AUTO_AUDIT_ON_RESUME = "auto_audit_on_resume"
        const val KEY_SHOW_SPLASH = "show_splash"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val KEY_HIGHEST_RANK = "highest_rank_level"
        const val KEY_BEST_SCORE = "best_security_score"
        const val KEY_LAST_AUDIT = "last_audit_timestamp"
        const val KEY_AUDIT_DAYS = "audit_days_set"
    }
}
