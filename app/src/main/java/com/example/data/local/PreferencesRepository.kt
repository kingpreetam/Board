package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sslc_master_prefs")

data class UserSettings(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val dailyQuestionTarget: Int = 15,
    val examTargetMillis: Long = defaultExamTargetMillis(),
    val privacyConsentGranted: Boolean = true,
    val scholarStars: Int = 0,
    val bonusStrategyUnlocked: Boolean = false
) {
    companion object {
        // Default target: March 20, 2027 (Tentative Karnataka SSLC 2027 Annual Exam window)
        fun defaultExamTargetMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(2027, Calendar.MARCH, 20, 9, 30, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
    }
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val DAILY_TARGET = intPreferencesKey("daily_question_target")
        val EXAM_TARGET_MILLIS = longPreferencesKey("exam_target_millis")
        val PRIVACY_CONSENT = booleanPreferencesKey("privacy_consent_granted")
        val SCHOLAR_STARS = intPreferencesKey("scholar_stars")
        val BONUS_STRATEGY_UNLOCKED = booleanPreferencesKey("bonus_strategy_unlocked")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME] ?: ThemePreference.SYSTEM.name
        val theme = runCatching { ThemePreference.valueOf(themeStr) }.getOrDefault(ThemePreference.SYSTEM)
        UserSettings(
            themePreference = theme,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            dailyQuestionTarget = prefs[Keys.DAILY_TARGET] ?: 15,
            examTargetMillis = prefs[Keys.EXAM_TARGET_MILLIS] ?: UserSettings.defaultExamTargetMillis(),
            privacyConsentGranted = prefs[Keys.PRIVACY_CONSENT] ?: true,
            scholarStars = prefs[Keys.SCHOLAR_STARS] ?: 0,
            bonusStrategyUnlocked = prefs[Keys.BONUS_STRATEGY_UNLOCKED] ?: false
        )
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = preference.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setDailyQuestionTarget(target: Int) {
        context.dataStore.edit { it[Keys.DAILY_TARGET] = target.coerceIn(5, 100) }
    }

    suspend fun setPrivacyConsentGranted(granted: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_CONSENT] = granted }
    }

    suspend fun grantRewardedBonus() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SCHOLAR_STARS] ?: 0
            prefs[Keys.SCHOLAR_STARS] = current + 1
            prefs[Keys.BONUS_STRATEGY_UNLOCKED] = true
        }
    }

    suspend fun resetRewardStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCHOLAR_STARS] = 0
            prefs[Keys.BONUS_STRATEGY_UNLOCKED] = false
        }
    }
}
