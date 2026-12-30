package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CurrencyOption
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.vyayaDataStore: DataStore<Preferences> by preferencesDataStore(name = "vyaya_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SEEDED_ONCE = booleanPreferencesKey("seeded_once")
        val SAMPLE_BANNER_DISMISSED = booleanPreferencesKey("sample_banner_dismissed")
    }

    val currencyFlow: Flow<CurrencyOption> = context.vyayaDataStore.data.map { prefs ->
        CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE] ?: CurrencyOption.INR.code)
    }

    val themeModeFlow: Flow<ThemeMode> = context.vyayaDataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            ThemeMode.DARK.name -> ThemeMode.DARK
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.LIGHT
        }
    }

    val sampleBannerDismissedFlow: Flow<Boolean> = context.vyayaDataStore.data.map { prefs ->
        prefs[Keys.SAMPLE_BANNER_DISMISSED] ?: false
    }

    suspend fun isSeededOnce(): Boolean {
        return context.vyayaDataStore.data.first()[Keys.SEEDED_ONCE] ?: false
    }

    suspend fun markSeededOnce() {
        context.vyayaDataStore.edit { it[Keys.SEEDED_ONCE] = true }
    }

    suspend fun setCurrency(option: CurrencyOption) {
        context.vyayaDataStore.edit { it[Keys.CURRENCY_CODE] = option.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.vyayaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setSampleBannerDismissed(dismissed: Boolean) {
        context.vyayaDataStore.edit { it[Keys.SAMPLE_BANNER_DISMISSED] = dismissed }
    }
}
