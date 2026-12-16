package com.example.download_time_calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.download_time_calculator.domain.model.CalculationMode
import com.example.download_time_calculator.domain.model.FileSizePreset
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.HistoryEntry
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedPreset
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.downCalcDataStore: DataStore<Preferences> by preferencesDataStore(name = "downcalc_prefs")

class DownCalcRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val DEFAULT_SPEED_UNIT = stringPreferencesKey("default_speed_unit")
        val DEFAULT_FILE_SIZE_UNIT = stringPreferencesKey("default_file_size_unit")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val NUMBER_FORMAT = stringPreferencesKey("number_format")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val CUSTOM_SPEED_PRESETS_JSON = stringPreferencesKey("custom_speed_presets_json")
        val CUSTOM_FILE_PRESETS_JSON = stringPreferencesKey("custom_file_presets_json")
    }

    private val dataFlow: Flow<Preferences> = context.downCalcDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val preferencesFlow: Flow<UserPreferences> = dataFlow.map { prefs ->
        UserPreferences(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            unitSystem = enumValueOrDefault(prefs[Keys.UNIT_SYSTEM], UnitSystem.DECIMAL_SI),
            defaultSpeedUnit = enumValueOrDefault(prefs[Keys.DEFAULT_SPEED_UNIT], SpeedUnit.MBPS),
            defaultFileSizeUnit = enumValueOrDefault(prefs[Keys.DEFAULT_FILE_SIZE_UNIT], FileSizeUnit.GIGABYTE),
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            numberFormat = enumValueOrDefault(prefs[Keys.NUMBER_FORMAT], NumberFormatPreference.STANDARD)
        )
    }

    val historyFlow: Flow<List<HistoryEntry>> = dataFlow.map { prefs ->
        decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty())
    }

    val customSpeedPresetsFlow: Flow<List<SpeedPreset>> = dataFlow.map { prefs ->
        decodeSpeedPresets(prefs[Keys.CUSTOM_SPEED_PRESETS_JSON].orEmpty())
    }

    val customFilePresetsFlow: Flow<List<FileSizePreset>> = dataFlow.map { prefs ->
        decodeFilePresets(prefs[Keys.CUSTOM_FILE_PRESETS_JSON].orEmpty())
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.downCalcDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setUnitSystem(system: UnitSystem) {
        context.downCalcDataStore.edit { it[Keys.UNIT_SYSTEM] = system.name }
    }

    suspend fun setDefaultSpeedUnit(unit: SpeedUnit) {
        context.downCalcDataStore.edit { it[Keys.DEFAULT_SPEED_UNIT] = unit.name }
    }

    suspend fun setDefaultFileSizeUnit(unit: FileSizeUnit) {
        context.downCalcDataStore.edit { it[Keys.DEFAULT_FILE_SIZE_UNIT] = unit.name }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.downCalcDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setNumberFormat(format: NumberFormatPreference) {
        context.downCalcDataStore.edit { it[Keys.NUMBER_FORMAT] = format.name }
    }

    suspend fun addHistoryEntry(entry: HistoryEntry) {
        context.downCalcDataStore.edit { prefs ->
            val current = decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty()).toMutableList()
            current.add(0, entry)
            val trimmed = if (current.size > 100) current.take(100) else current
            prefs[Keys.HISTORY_JSON] = encodeHistory(trimmed)
        }
    }

    suspend fun deleteHistoryEntry(id: String) {
        context.downCalcDataStore.edit { prefs ->
            val updated = decodeHistory(prefs[Keys.HISTORY_JSON].orEmpty()).filterNot { it.id == id }
            prefs[Keys.HISTORY_JSON] = encodeHistory(updated)
        }
    }

    suspend fun clearHistory() {
        context.downCalcDataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = "[]"
        }
    }

    suspend fun addCustomSpeedPreset(preset: SpeedPreset) {
        context.downCalcDataStore.edit { prefs ->
            val current = decodeSpeedPresets(prefs[Keys.CUSTOM_SPEED_PRESETS_JSON].orEmpty())
                .filterNot { it.value == preset.value && it.unit == preset.unit }
            val updated = listOf(preset.copy(isCustom = true)) + current
            prefs[Keys.CUSTOM_SPEED_PRESETS_JSON] = encodeSpeedPresets(updated)
        }
    }

    suspend fun removeCustomSpeedPreset(id: String) {
        context.downCalcDataStore.edit { prefs ->
            val updated = decodeSpeedPresets(prefs[Keys.CUSTOM_SPEED_PRESETS_JSON].orEmpty())
                .filterNot { it.id == id }
            prefs[Keys.CUSTOM_SPEED_PRESETS_JSON] = encodeSpeedPresets(updated)
        }
    }

    suspend fun addCustomFilePreset(preset: FileSizePreset) {
        context.downCalcDataStore.edit { prefs ->
            val current = decodeFilePresets(prefs[Keys.CUSTOM_FILE_PRESETS_JSON].orEmpty())
                .filterNot { it.value == preset.value && it.unit == preset.unit }
            val updated = listOf(preset.copy(isCustom = true)) + current
            prefs[Keys.CUSTOM_FILE_PRESETS_JSON] = encodeFilePresets(updated)
        }
    }

    suspend fun removeCustomFilePreset(id: String) {
        context.downCalcDataStore.edit { prefs ->
            val updated = decodeFilePresets(prefs[Keys.CUSTOM_FILE_PRESETS_JSON].orEmpty())
                .filterNot { it.id == id }
            prefs[Keys.CUSTOM_FILE_PRESETS_JSON] = encodeFilePresets(updated)
        }
    }

    private fun encodeHistory(entries: List<HistoryEntry>): String {
        val arr = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("timestampMillis", entry.timestampMillis)
                put("mode", entry.mode.name)
                put("fileSizeSummary", entry.fileSizeSummary)
                put("speedSummary", entry.speedSummary)
                put("durationSummary", entry.durationSummary)
                put("reuseFileSizeInput", entry.reuseFileSizeInput)
                put("reuseFileSizeUnit", entry.reuseFileSizeUnit.name)
                put("reuseSpeedInput", entry.reuseSpeedInput)
                put("reuseSpeedUnit", entry.reuseSpeedUnit.name)
                put("reuseUnitSystem", entry.reuseUnitSystem.name)
                put("reuseEfficiency", entry.reuseEfficiency)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String): List<HistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = obj.optString("id"),
                            timestampMillis = obj.optLong("timestampMillis"),
                            mode = enumValueOrDefault(obj.optString("mode"), CalculationMode.DOWNLOAD_TIME),
                            fileSizeSummary = obj.optString("fileSizeSummary"),
                            speedSummary = obj.optString("speedSummary"),
                            durationSummary = obj.optString("durationSummary"),
                            reuseFileSizeInput = obj.optString("reuseFileSizeInput"),
                            reuseFileSizeUnit = enumValueOrDefault(
                                obj.optString("reuseFileSizeUnit"),
                                FileSizeUnit.GIGABYTE
                            ),
                            reuseSpeedInput = obj.optString("reuseSpeedInput"),
                            reuseSpeedUnit = enumValueOrDefault(
                                obj.optString("reuseSpeedUnit"),
                                SpeedUnit.MBPS
                            ),
                            reuseUnitSystem = enumValueOrDefault(
                                obj.optString("reuseUnitSystem"),
                                UnitSystem.DECIMAL_SI
                            ),
                            reuseEfficiency = obj.optInt("reuseEfficiency", 100)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeSpeedPresets(presets: List<SpeedPreset>): String {
        val arr = JSONArray()
        for (p in presets) {
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("value", p.value)
                put("unit", p.unit.name)
            })
        }
        return arr.toString()
    }

    private fun decodeSpeedPresets(raw: String): List<SpeedPreset> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SpeedPreset(
                            id = obj.optString("id"),
                            value = obj.optString("value"),
                            unit = enumValueOrDefault(obj.optString("unit"), SpeedUnit.MBPS),
                            isCustom = true
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeFilePresets(presets: List<FileSizePreset>): String {
        val arr = JSONArray()
        for (p in presets) {
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("value", p.value)
                put("unit", p.unit.name)
            })
        }
        return arr.toString()
    }

    private fun decodeFilePresets(raw: String): List<FileSizePreset> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        FileSizePreset(
                            id = obj.optString("id"),
                            value = obj.optString("value"),
                            unit = enumValueOrDefault(obj.optString("unit"), FileSizeUnit.GIGABYTE),
                            isCustom = true
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return try {
            enumValueOf<T>(raw)
        } catch (_: IllegalArgumentException) {
            default
        }
    }
}
