package com.example.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.biseDataStore: DataStore<Preferences> by preferencesDataStore(name = "bise_sargodha_prefs")

data class AppPreferences(
    val darkMode: Boolean = false,
    val preferredLanguage: String = "en",
    val notifyResults: Boolean = true,
    val notifyAdmissions: Boolean = true,
    val notifyDateSheets: Boolean = true,
    val notifyRollSlips: Boolean = true,
    val notifyPressReleases: Boolean = true,
    val notifyTenders: Boolean = false,
    val recentRollNumber: String = "",
    val rewardCredits: Int = 0,
    val examPrepUnlocked: Boolean = false
)

class PreferencesRepository(context: Context) {
    private val dataStore = context.applicationContext.biseDataStore

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val NOTIFY_RESULTS = booleanPreferencesKey("notify_results")
        val NOTIFY_ADMISSIONS = booleanPreferencesKey("notify_admissions")
        val NOTIFY_DATE_SHEETS = booleanPreferencesKey("notify_date_sheets")
        val NOTIFY_ROLL_SLIPS = booleanPreferencesKey("notify_roll_slips")
        val NOTIFY_PRESS_RELEASES = booleanPreferencesKey("notify_press_releases")
        val NOTIFY_TENDERS = booleanPreferencesKey("notify_tenders")
        val RECENT_ROLL_NUMBER = stringPreferencesKey("recent_roll_number")
        val REWARD_CREDITS = intPreferencesKey("reward_credits")
        val EXAM_PREP_UNLOCKED = booleanPreferencesKey("exam_prep_unlocked")
    }

    val preferencesFlow: Flow<AppPreferences> = dataStore.data.map { prefs ->
        AppPreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE] ?: "en",
            notifyResults = prefs[Keys.NOTIFY_RESULTS] ?: true,
            notifyAdmissions = prefs[Keys.NOTIFY_ADMISSIONS] ?: true,
            notifyDateSheets = prefs[Keys.NOTIFY_DATE_SHEETS] ?: true,
            notifyRollSlips = prefs[Keys.NOTIFY_ROLL_SLIPS] ?: true,
            notifyPressReleases = prefs[Keys.NOTIFY_PRESS_RELEASES] ?: true,
            notifyTenders = prefs[Keys.NOTIFY_TENDERS] ?: false,
            recentRollNumber = prefs[Keys.RECENT_ROLL_NUMBER] ?: "",
            rewardCredits = prefs[Keys.REWARD_CREDITS] ?: 0,
            examPrepUnlocked = prefs[Keys.EXAM_PREP_UNLOCKED] ?: false
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setPreferredLanguage(lang: String) {
        val safeLang = if (lang == "ur") "ur" else "en"
        dataStore.edit { it[Keys.PREFERRED_LANGUAGE] = safeLang }
    }

    suspend fun setRecentRollNumber(rollNumber: String) {
        dataStore.edit { it[Keys.RECENT_ROLL_NUMBER] = rollNumber.trim() }
    }

    suspend fun recordAdRewardEarned(amount: Int) {
        val increment = amount.coerceAtLeast(1)
        dataStore.edit { prefs ->
            val current = prefs[Keys.REWARD_CREDITS] ?: 0
            prefs[Keys.REWARD_CREDITS] = current + increment
            prefs[Keys.EXAM_PREP_UNLOCKED] = true
        }
    }

    suspend fun updateNotificationPreference(keyName: String, enabled: Boolean) {
        dataStore.edit { prefs ->
            when (keyName) {
                "results" -> prefs[Keys.NOTIFY_RESULTS] = enabled
                "admissions" -> prefs[Keys.NOTIFY_ADMISSIONS] = enabled
                "dateSheets" -> prefs[Keys.NOTIFY_DATE_SHEETS] = enabled
                "rollSlips" -> prefs[Keys.NOTIFY_ROLL_SLIPS] = enabled
                "pressReleases" -> prefs[Keys.NOTIFY_PRESS_RELEASES] = enabled
                "tenders" -> prefs[Keys.NOTIFY_TENDERS] = enabled
            }
        }
    }
}
