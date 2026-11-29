package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.InkThickness
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notebookDataStore: DataStore<Preferences> by preferencesDataStore(name = "kletochka_prefs")

data class NotebookSettings(
    val solvedLevelIds: Set<Int> = emptySet(),
    val lastPlayedLevelId: Int = 1,
    val hapticsEnabled: Boolean = true,
    val blueprintDarkMode: Boolean = false,
    val inkThickness: InkThickness = InkThickness.MEDIUM
)

class NotebookPreferences(private val context: Context) {

    private object Keys {
        val SOLVED_IDS = stringSetPreferencesKey("solved_level_ids")
        val LAST_LEVEL_ID = intPreferencesKey("last_level_id")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val BLUEPRINT_DARK = booleanPreferencesKey("blueprint_dark_mode")
        val INK_THICKNESS = stringPreferencesKey("ink_thickness")
    }

    val settingsFlow: Flow<NotebookSettings> = context.notebookDataStore.data.map { prefs ->
        val solved = prefs[Keys.SOLVED_IDS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        val lastId = prefs[Keys.LAST_LEVEL_ID] ?: 1
        val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
        val blueprint = prefs[Keys.BLUEPRINT_DARK] ?: false
        val thicknessName = prefs[Keys.INK_THICKNESS] ?: InkThickness.MEDIUM.name
        val thickness = InkThickness.entries.firstOrNull { it.name == thicknessName } ?: InkThickness.MEDIUM

        NotebookSettings(
            solvedLevelIds = solved,
            lastPlayedLevelId = lastId,
            hapticsEnabled = haptics,
            blueprintDarkMode = blueprint,
            inkThickness = thickness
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

    suspend fun setBlueprintDarkMode(enabled: Boolean) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.BLUEPRINT_DARK] = enabled
        }
    }

    suspend fun setInkThickness(thickness: InkThickness) {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.INK_THICKNESS] = thickness.name
        }
    }

    suspend fun resetProgress() {
        context.notebookDataStore.edit { prefs ->
            prefs[Keys.SOLVED_IDS] = emptySet()
            prefs[Keys.LAST_LEVEL_ID] = 1
        }
    }
}
