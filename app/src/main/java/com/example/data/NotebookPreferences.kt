package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notebookDataStore: DataStore<Preferences> by preferencesDataStore(name = "kletochka_prefs")

data class NotebookSettings(
    val solvedLevelIds: Set<Int> = emptySet(),
    val lastPlayedLevelId: Int = 1,
    val hapticsEnabled: Boolean = true,
    val ambientEnabled: Boolean = true,
    val sfxEnabled: Boolean = true
)

class NotebookPreferences(private val context: Context) {

    private object Keys {
        val SOLVED_IDS = stringSetPreferencesKey("solved_level_ids")
        val LAST_LEVEL_ID = intPreferencesKey("last_level_id")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AMBIENT_ENABLED = booleanPreferencesKey("ambient_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
    }

    val settingsFlow: Flow<NotebookSettings> = context.notebookDataStore.data.map { prefs ->
        val solved = prefs[Keys.SOLVED_IDS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        val lastId = prefs[Keys.LAST_LEVEL_ID] ?: 1
        val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
        val ambient = prefs[Keys.AMBIENT_ENABLED] ?: true
        val sfx = prefs[Keys.SFX_ENABLED] ?: true

        NotebookSettings(
            solvedLevelIds = solved,
            lastPlayedLevelId = lastId,
            hapticsEnabled = haptics,
            ambientEnabled = ambient,
            sfxEnabled = sfx
        )
    }

    suspend fun markLevelSolved(levelId: Int) {
        context.notebookDataStore.edit { prefs ->
            val current = prefs[Keys.SOLVED_IDS] ?: emptySet()
            prefs[Keys.SOLVED_IDS] = current + levelId.toString()
        }
    }

    suspend fun setLastPlayedLevel(levelId: Int) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.LAST_LEVEL_ID] = levelId
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setAmbientEnabled(enabled: Boolean) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_ENABLED] = enabled
        }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.SFX_ENABLED] = enabled
        }
    }

    suspend fun resetProgress() {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.SOLVED_IDS] = emptySet()
            prefs[Keys.LAST_LEVEL_ID] = 1
        }
    }
}
