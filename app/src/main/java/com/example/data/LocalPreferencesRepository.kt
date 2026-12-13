package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.loanSaathiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "loansaathi_local_prefs"
)

data class LocalPrefsState(
    val language: AppLanguage = AppLanguage.HINGLISH,
    val checkedDocKeys: Set<String> = emptySet(),
    val aiUsedToday: Int = 0
)

class LocalPreferencesRepository(private val context: Context) {

    companion object {
        const val DAILY_AI_LIMIT = 10
        private val KEY_LANGUAGE = stringPreferencesKey("ls_lang")
        private val KEY_DOC_TICKS = stringSetPreferencesKey("ls_doc_ticks")
        private val KEY_QUOTA_DATE = stringPreferencesKey("ls_ai_quota_date")
        private val KEY_QUOTA_USED = intPreferencesKey("ls_ai_quota_used")
    }

    private fun todayStamp(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val prefsFlow: Flow<LocalPrefsState> = context.loanSaathiDataStore.data.map { prefs ->
        val langCode = prefs[KEY_LANGUAGE] ?: AppLanguage.HINGLISH.code
        val language = if (langCode == AppLanguage.ENGLISH.code) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINGLISH
        }
        val checkedDocs = prefs[KEY_DOC_TICKS] ?: emptySet()
        val storedDate = prefs[KEY_QUOTA_DATE]
        val usedToday = if (storedDate == todayStamp()) {
            prefs[KEY_QUOTA_USED] ?: 0
        } else {
            0
        }
        LocalPrefsState(
            language = language,
            checkedDocKeys = checkedDocs,
            aiUsedToday = usedToday
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.loanSaathiDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }

    suspend fun toggleDocTick(key: String) {
        context.loanSaathiDataStore.edit { prefs ->
            val current = prefs[KEY_DOC_TICKS] ?: emptySet()
            prefs[KEY_DOC_TICKS] = if (key in current) current - key else current + key
        }
    }

    suspend fun incrementDailyAiQuota() {
        val today = todayStamp()
        context.loanSaathiDataStore.edit { prefs ->
            val storedDate = prefs[KEY_QUOTA_DATE]
            val currentUsed = if (storedDate == today) prefs[KEY_QUOTA_USED] ?: 0 else 0
            prefs[KEY_QUOTA_DATE] = today
            prefs[KEY_QUOTA_USED] = currentUsed + 1
        }
    }

    /**
     * DPDP Act compliance: wipes all locally stored preferences immediately.
     */
    suspend fun clearAllLocalData() {
        context.loanSaathiDataStore.edit { it.clear() }
    }
}
