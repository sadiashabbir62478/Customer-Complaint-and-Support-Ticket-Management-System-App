package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "resolvedesk_prefs")

data class AppPreferences(
    val currentUserId: String? = null,
    val hasCompletedOnboarding: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val statusAlertsEnabled: Boolean = true,
    val chatAlertsEnabled: Boolean = true,
    val slaRemindersEnabled: Boolean = true,
    val compactCardsEnabled: Boolean = false,
    val rememberEmail: String = ""
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STATUS_ALERTS = booleanPreferencesKey("status_alerts")
        val CHAT_ALERTS = booleanPreferencesKey("chat_alerts")
        val SLA_REMINDERS = booleanPreferencesKey("sla_reminders")
        val COMPACT_CARDS = booleanPreferencesKey("compact_cards")
        val REMEMBER_EMAIL = stringPreferencesKey("remember_email")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            currentUserId = prefs[Keys.CURRENT_USER_ID],
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            themePreference = ThemePreference.fromString(prefs[Keys.THEME_MODE] ?: ThemePreference.SYSTEM.name),
            statusAlertsEnabled = prefs[Keys.STATUS_ALERTS] ?: true,
            chatAlertsEnabled = prefs[Keys.CHAT_ALERTS] ?: true,
            slaRemindersEnabled = prefs[Keys.SLA_REMINDERS] ?: true,
            compactCardsEnabled = prefs[Keys.COMPACT_CARDS] ?: false,
            rememberEmail = prefs[Keys.REMEMBER_EMAIL] ?: ""
        )
    }

    suspend fun setCurrentUser(userId: String?, rememberEmail: String? = null) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.CURRENT_USER_ID)
            } else {
                prefs[Keys.CURRENT_USER_ID] = userId
            }
            if (rememberEmail != null) {
                prefs[Keys.REMEMBER_EMAIL] = rememberEmail
            }
        }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setStatusAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.STATUS_ALERTS] = enabled }
    }

    suspend fun setChatAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHAT_ALERTS] = enabled }
    }

    suspend fun setSlaReminders(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SLA_REMINDERS] = enabled }
    }

    suspend fun setCompactCards(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMPACT_CARDS] = enabled }
    }
}
