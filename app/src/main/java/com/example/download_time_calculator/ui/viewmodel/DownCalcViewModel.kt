package com.example.download_time_calculator.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.download_time_calculator.data.DefaultPresets
import com.example.download_time_calculator.data.DownCalcRepository
import com.example.download_time_calculator.data.UserPreferences
import com.example.download_time_calculator.domain.engine.DownloadCalculatorEngine
import com.example.download_time_calculator.domain.engine.NumberFormatter
import com.example.download_time_calculator.domain.model.BatchFileEntry
import com.example.download_time_calculator.domain.model.BatchMode
import com.example.download_time_calculator.domain.model.CalculationMode
import com.example.download_time_calculator.domain.model.FileSizePreset
import com.example.download_time_calculator.domain.model.FileSizeUnit
import com.example.download_time_calculator.domain.model.FluctuationProfile
import com.example.download_time_calculator.domain.model.HistoryEntry
import com.example.download_time_calculator.domain.model.NumberFormatPreference
import com.example.download_time_calculator.domain.model.SpeedPreset
import com.example.download_time_calculator.domain.model.SpeedUnit
import com.example.download_time_calculator.domain.model.UnitSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.UUID

class DownCalcViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DownCalcRepository(application.applicationContext)

    val preferences: StateFlow<UserPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val history: StateFlow<List<HistoryEntry>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val customSpeedPresets: StateFlow<List<SpeedPreset>> = repository.customSpeedPresetsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val customFilePresets: StateFlow<List<FileSizePreset>> = repository.customFilePresetsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _mainState = MutableStateFlow(MainCalculatorUiState())
    val mainState: StateFlow<MainCalculatorUiState> = _mainState.asStateFlow()

    private val _speedRangeState = MutableStateFlow(SpeedRangeUiState())
    val speedRangeState: StateFlow<SpeedRangeUiState> = _speedRangeState.asStateFlow()

    private val _speedFinderState = MutableStateFlow(SpeedFinderUiState())
    val speedFinderState: StateFlow<SpeedFinderUiState> = _speedFinderState.asStateFlow()

    private val _capacityState = MutableStateFlow(CapacityFinderUiState())
    val capacityState: StateFlow<CapacityFinderUiState> = _capacityState.asStateFlow()

    private val _batchState = MutableStateFlow(BatchCalculatorUiState())
    val batchState: StateFlow<BatchCalculatorUiState> = _batchState.asStateFlow()

    private val _simulatorState = MutableStateFlow(SimulatorUiState())
    val simulatorState: StateFlow<SimulatorUiState> = _simulatorState.asStateFlow()

    private val _converterState = MutableStateFlow(SpeedConverterUiState())
    val converterState: StateFlow<SpeedConverterUiState> = _converterState.asStateFlow()

    private val _pauseResumeState = MutableStateFlow(PauseResumeUiState())
    val pauseResumeState: StateFlow<PauseResumeUiState> = _pauseResumeState.asStateFlow()

    private val _deadlineState = MutableStateFlow(DeadlineUiState())
    val deadlineState: StateFlow<DeadlineUiState> = _deadlineState.asStateFlow()

    private val _comparisonState = MutableStateFlow(ComparisonUiState())
    val comparisonState: StateFlow<ComparisonUiState> = _comparisonState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = repository.preferencesFlow.first()
            _mainState.update {
                it.copy(
                    fileSizeUnit = prefs.defaultFileSizeUnit,
                    speedUnit = prefs.defaultSpeedUnit
                )
            }
            calculateMain()
            calculateSpeedRange()
            calculateSpeedFinder()
            calculateCapacity()
            calculateBatch()
            runSimulation()
            convertSpeed()
            calculatePauseResume()
            calculateDeadline()
            calculateComparison()
        }
    }

    // --- Preferences Actions ---

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun setUnitSystem(system: UnitSystem) {
        viewModelScope.launch {
            repository.setUnitSystem(system)
            recalculateAllForUnitSystem(system)
        }
    }

    fun setDefaultSpeedUnit(unit: SpeedUnit) {
        viewModelScope.launch { repository.setDefaultSpeedUnit(unit) }
    }

    fun setDefaultFileSizeUnit(unit: FileSizeUnit) {
        viewModelScope.launch { repository.setDefaultFileSizeUnit(unit) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun setNumberFormat(format: NumberFormatPreference) {
        viewModelScope.launch { repository.setNumberFormat(format) }
    }

    private fun recalculateAllForUnitSystem(system: UnitSystem) {
        if (_mainState.value.result != null) calculateMain(unitSystemOverride = system)
        if (_speedRangeState.value.result != null) calculateSpeedRange(unitSystemOverride = system)
        if (_speedFinderState.value.result != null) calculateSpeedFinder(unitSystemOverride = system)
        if (_capacityState.value.result != null) calculateCapacity(unitSystemOverride = system)
        if (_batchState.value.result != null) calculateBatch(unitSystemOverride = system)
        if (_simulatorState.value.result != null) runSimulation(unitSystemOverride = system)
        if (_pauseResumeState.value.result != null) calculatePauseResume(unitSystemOverride = system)
        if (_deadlineState.value.result != null) calculateDeadline(unitSystemOverride = system)
        if (_comparisonState.value.rows.isNotEmpty()) calculateComparison(unitSystemOverride = system)
    }

    // --- Main Calculator Actions ---

    fun updateMainFileSize(input: String) {
        _mainState.update { it.copy(fileSizeInput = input, errorMessage = null, savedToHistory = false) }
    }

    fun updateMainFileSizeUnit(unit: FileSizeUnit) {
        _mainState.update { it.copy(fileSizeUnit = unit, errorMessage = null, savedToHistory = false) }
    }

    fun updateMainSpeed(input: String) {
        _mainState.update { it.copy(speedInput = input, errorMessage = null, savedToHistory = false) }
    }

    fun updateMainSpeedUnit(unit: SpeedUnit) {
        _mainState.update { it.copy(speedUnit = unit, errorMessage = null, savedToHistory = false) }
    }

    fun updateMainEfficiency(percent: Int) {
        _mainState.update {
            it.copy(efficiencyPercent = percent.coerceIn(1, 100), errorMessage = null, savedToHistory = false)
        }
    }

    fun toggleMainResultDetail() {
        _mainState.update { it.copy(isDetailedView = !it.isDetailedView) }
    }

    fun applyFilePreset(preset: FileSizePreset) {
        _mainState.update {
            it.copy(
                fileSizeInput = preset.value,
                fileSizeUnit = preset.unit,
                errorMessage = null,
                savedToHistory = false
            )
        }
    }

    fun applySpeedPreset(preset: SpeedPreset) {
        _mainState.update {
            it.copy(
                speedInput = preset.value,
                speedUnit = preset.unit,
                errorMessage = null,
                savedToHistory = false
            )
        }
    }

    fun applyQuickCalculation(sizeValue: String, sizeUnit: FileSizeUnit, speedValue: String, speedUnit: SpeedUnit) {
        _mainState.update {
            it.copy(
                fileSizeInput = sizeValue,
                fileSizeUnit = sizeUnit,
                speedInput = speedValue,
                speedUnit = speedUnit,
                errorMessage = null,
                savedToHistory = false
            )
        }
        calculateMain()
    }

    fun calculateMain(unitSystemOverride: UnitSystem? = null) {
        val state = _mainState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        val speed = DownloadCalculatorEngine.parsePositiveDecimal(state.speedInput)

        if (fileSize == null) {
            _mainState.update {
                it.copy(errorMessage = "Please enter a valid file size greater than 0.")
            }
            return
        }
        if (speed == null) {
            _mainState.update {
                it.copy(errorMessage = "Please enter a valid download speed greater than 0.")
            }
            return
        }

        val prefs = preferences.value
        val sys = unitSystemOverride ?: prefs.unitSystem
        val result = DownloadCalculatorEngine.calculateDownloadTime(
            fileSize = fileSize,
            fileSizeUnit = state.fileSizeUnit,
            speed = speed,
            speedUnit = state.speedUnit,
            unitSystem = sys,
            efficiencyPercent = state.efficiencyPercent,
            numberFormat = prefs.numberFormat
        )
        _mainState.update {
            it.copy(result = result, errorMessage = null, savedToHistory = false)
        }
    }

    fun saveMainToHistory() {
        val state = _mainState.value
        val res = state.result ?: return
        val prefs = preferences.value
        val effText = if (state.efficiencyPercent < 100) " (${state.efficiencyPercent}% eff.)" else ""
        val entry = HistoryEntry(
            id = UUID.randomUUID().toString(),
            timestampMillis = System.currentTimeMillis(),
            mode = CalculationMode.DOWNLOAD_TIME,
            fileSizeSummary = res.fileSizeLabel,
            speedSummary = "${res.speedLabel}$effText",
            durationSummary = res.duration.toReadableSentence(),
            reuseFileSizeInput = state.fileSizeInput,
            reuseFileSizeUnit = state.fileSizeUnit,
            reuseSpeedInput = state.speedInput,
            reuseSpeedUnit = state.speedUnit,
            reuseUnitSystem = prefs.unitSystem,
            reuseEfficiency = state.efficiencyPercent
        )
        viewModelScope.launch {
            repository.addHistoryEntry(entry)
            _mainState.update { it.copy(savedToHistory = true) }
        }
    }

    // --- Custom Presets ---

    fun addCustomSpeedPreset(value: String, unit: SpeedUnit): Boolean {
        if (DownloadCalculatorEngine.parsePositiveDecimal(value) == null) return false
        val preset = SpeedPreset(
            id = "custom_sp_${UUID.randomUUID()}",
            value = value.trim(),
            unit = unit,
            isCustom = true
        )
        viewModelScope.launch { repository.addCustomSpeedPreset(preset) }
        return true
    }

    fun removeCustomSpeedPreset(id: String) {
        viewModelScope.launch { repository.removeCustomSpeedPreset(id) }
    }

    fun addCustomFilePreset(value: String, unit: FileSizeUnit): Boolean {
        if (DownloadCalculatorEngine.parsePositiveDecimal(value) == null) return false
        val preset = FileSizePreset(
            id = "custom_fs_${UUID.randomUUID()}",
            value = value.trim(),
            unit = unit,
            isCustom = true
        )
        viewModelScope.launch { repository.addCustomFilePreset(preset) }
        return true
    }

    fun removeCustomFilePreset(id: String) {
        viewModelScope.launch { repository.removeCustomFilePreset(id) }
    }

    fun allSpeedPresets(): List<SpeedPreset> = customSpeedPresets.value + DefaultPresets.speedPresets

    fun allFilePresets(): List<FileSizePreset> = customFilePresets.value + DefaultPresets.fileSizePresets

    // --- Min / Avg / Max Speed Range ---

    fun updateSpeedRangeFileSize(input: String) {
        _speedRangeState.update { it.copy(fileSizeInput = input, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateSpeedRangeFileUnit(unit: FileSizeUnit) {
        _speedRangeState.update { it.copy(fileSizeUnit = unit, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateMinSpeed(input: String) {
        _speedRangeState.update { it.copy(minSpeedInput = input, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateMinSpeedUnit(unit: SpeedUnit) {
        _speedRangeState.update { it.copy(minSpeedUnit = unit, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateMaxSpeed(input: String) {
        _speedRangeState.update { it.copy(maxSpeedInput = input, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateMaxSpeedUnit(unit: SpeedUnit) {
        _speedRangeState.update { it.copy(maxSpeedUnit = unit, savedToHistory = false) }
        calculateSpeedRange()
    }

    fun updateSpeedRangeEfficiency(percent: Int) {
        _speedRangeState.update { it.copy(efficiencyPercent = percent.coerceIn(1, 100), savedToHistory = false) }
        calculateSpeedRange()
    }

    fun calculateSpeedRange(unitSystemOverride: UnitSystem? = null) {
        val state = _speedRangeState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        if (fileSize == null) {
            _speedRangeState.update { it.copy(result = null, errorMessage = "Enter a valid file size greater than 0.") }
            return
        }

        val minRaw = state.minSpeedInput.trim()
        val maxRaw = state.maxSpeedInput.trim()

        val minSpeed = if (minRaw.isEmpty()) null else DownloadCalculatorEngine.parsePositiveDecimal(minRaw)
        val maxSpeed = if (maxRaw.isEmpty()) null else DownloadCalculatorEngine.parsePositiveDecimal(maxRaw)

        if (minRaw.isNotEmpty() && minSpeed == null) {
            _speedRangeState.update { it.copy(result = null, errorMessage = "Minimum speed must be greater than 0.") }
            return
        }
        if (maxRaw.isNotEmpty() && maxSpeed == null) {
            _speedRangeState.update { it.copy(result = null, errorMessage = "Maximum speed must be greater than 0.") }
            return
        }

        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateSpeedRange(
            fileSize = fileSize,
            fileSizeUnit = state.fileSizeUnit,
            minSpeed = minSpeed,
            minSpeedUnit = state.minSpeedUnit,
            maxSpeed = maxSpeed,
            maxSpeedUnit = state.maxSpeedUnit,
            unitSystem = sys,
            efficiencyPercent = state.efficiencyPercent
        ).onSuccess { res ->
            _speedRangeState.update { it.copy(result = res, errorMessage = null) }
        }.onFailure { err ->
            _speedRangeState.update { it.copy(result = null, errorMessage = err.message) }
        }
    }

    fun saveSpeedRangeToHistory() {
        val state = _speedRangeState.value
        val res = state.result ?: return
        val prefs = preferences.value
        val speedDesc = buildString {
            if (res.slowest != null) append("Min ${NumberFormatter.formatDecimal(res.slowest.speedMbps, prefs.numberFormat)} Mbps")
            if (res.slowest != null && res.fastest != null) append(" – ")
            if (res.fastest != null) append("Max ${NumberFormatter.formatDecimal(res.fastest.speedMbps, prefs.numberFormat)} Mbps")
        }
        val durDesc = res.average?.duration?.toReadableSentence()
            ?: res.slowest?.duration?.toReadableSentence()
            ?: res.fastest?.duration?.toReadableSentence().orEmpty()
        saveModeHistory(
            mode = CalculationMode.SPEED_RANGE,
            fileSizeSummary = "${state.fileSizeInput} ${state.fileSizeUnit.displaySymbol(prefs.unitSystem)}",
            speedSummary = speedDesc,
            durationSummary = durDesc
        )
        _speedRangeState.update { it.copy(savedToHistory = true) }
    }

    // --- Speed Finder (Reverse Calculator) ---

    fun updateSpeedFinderFileSize(input: String) {
        _speedFinderState.update { it.copy(fileSizeInput = input, savedToHistory = false) }
        calculateSpeedFinder()
    }

    fun updateSpeedFinderFileUnit(unit: FileSizeUnit) {
        _speedFinderState.update { it.copy(fileSizeUnit = unit, savedToHistory = false) }
        calculateSpeedFinder()
    }

    fun updateSpeedFinderTime(hours: String, minutes: String, seconds: String) {
        _speedFinderState.update {
            it.copy(hoursInput = hours, minutesInput = minutes, secondsInput = seconds, savedToHistory = false)
        }
        calculateSpeedFinder()
    }

    fun calculateSpeedFinder(unitSystemOverride: UnitSystem? = null) {
        val state = _speedFinderState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        if (fileSize == null) {
            _speedFinderState.update { it.copy(result = null, errorMessage = "Enter a valid file size greater than 0.") }
            return
        }
        val h = parseTimeField(state.hoursInput)
        val m = parseTimeField(state.minutesInput)
        val s = parseTimeField(state.secondsInput)
        if (h == null || m == null || s == null) {
            _speedFinderState.update { it.copy(result = null, errorMessage = "Time values cannot be negative.") }
            return
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateRequiredSpeed(fileSize, state.fileSizeUnit, h, m, s, sys)
            .onSuccess { res ->
                _speedFinderState.update { it.copy(result = res, errorMessage = null) }
            }.onFailure { err ->
                _speedFinderState.update { it.copy(result = null, errorMessage = err.message) }
            }
    }

    fun saveSpeedFinderToHistory() {
        val state = _speedFinderState.value
        val res = state.result ?: return
        val prefs = preferences.value
        val primary = res.primaryBitConversion
        saveModeHistory(
            mode = CalculationMode.SPEED_FINDER,
            fileSizeSummary = "${state.fileSizeInput} ${state.fileSizeUnit.displaySymbol(prefs.unitSystem)}",
            speedSummary = "${NumberFormatter.formatDecimal(primary.value, prefs.numberFormat)} ${primary.unit.symbol}",
            durationSummary = DownloadCalculatorEngine.formatDuration(res.totalSeconds).toReadableSentence()
        )
        _speedFinderState.update { it.copy(savedToHistory = true) }
    }

    // --- Capacity / Time Finder ---

    fun updateCapacitySpeed(input: String) {
        _capacityState.update { it.copy(speedInput = input, savedToHistory = false) }
        calculateCapacity()
    }

    fun updateCapacitySpeedUnit(unit: SpeedUnit) {
        _capacityState.update { it.copy(speedUnit = unit, savedToHistory = false) }
        calculateCapacity()
    }

    fun updateCapacityTime(hours: String, minutes: String, seconds: String) {
        _capacityState.update {
            it.copy(hoursInput = hours, minutesInput = minutes, secondsInput = seconds, savedToHistory = false)
        }
        calculateCapacity()
    }

    fun updateCapacityEfficiency(percent: Int) {
        _capacityState.update { it.copy(efficiencyPercent = percent.coerceIn(1, 100), savedToHistory = false) }
        calculateCapacity()
    }

    fun calculateCapacity(unitSystemOverride: UnitSystem? = null) {
        val state = _capacityState.value
        val speed = DownloadCalculatorEngine.parsePositiveDecimal(state.speedInput)
        if (speed == null) {
            _capacityState.update { it.copy(result = null, errorMessage = "Enter a valid speed greater than 0.") }
            return
        }
        val h = parseTimeField(state.hoursInput)
        val m = parseTimeField(state.minutesInput)
        val s = parseTimeField(state.secondsInput)
        if (h == null || m == null || s == null) {
            _capacityState.update { it.copy(result = null, errorMessage = "Time values cannot be negative.") }
            return
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateDownloadableCapacity(
            speed, state.speedUnit, h, m, s, sys, state.efficiencyPercent
        ).onSuccess { res ->
            _capacityState.update { it.copy(result = res, errorMessage = null) }
        }.onFailure { err ->
            _capacityState.update { it.copy(result = null, errorMessage = err.message) }
        }
    }

    fun saveCapacityToHistory() {
        val state = _capacityState.value
        val res = state.result ?: return
        val prefs = preferences.value
        saveModeHistory(
            mode = CalculationMode.TIME_FINDER,
            fileSizeSummary = NumberFormatter.formatFileSizeFromBits(res.totalBits, prefs.unitSystem, prefs.numberFormat),
            speedSummary = "${state.speedInput} ${state.speedUnit.symbol}",
            durationSummary = res.duration.toReadableSentence()
        )
        _capacityState.update { it.copy(savedToHistory = true) }
    }

    // --- Batch Download Calculator ---

    fun updateBatchNewFile(name: String, size: String, unit: FileSizeUnit) {
        _batchState.update { it.copy(newFileName = name, newFileSize = size, newFileUnit = unit) }
    }

    fun addBatchFile() {
        val state = _batchState.value
        if (DownloadCalculatorEngine.parsePositiveDecimal(state.newFileSize) == null) {
            _batchState.update { it.copy(errorMessage = "Enter a valid positive file size before adding.") }
            return
        }
        val nextIndex = state.entries.size + 1
        val name = state.newFileName.trim().ifEmpty { "File $nextIndex" }
        val newEntry = BatchFileEntry(
            id = UUID.randomUUID().toString(),
            name = name,
            sizeInput = state.newFileSize.trim(),
            unit = state.newFileUnit
        )
        _batchState.update {
            it.copy(
                entries = it.entries + newEntry,
                newFileName = "",
                newFileSize = "",
                errorMessage = null,
                savedToHistory = false
            )
        }
        calculateBatch()
    }

    fun removeBatchFile(id: String) {
        _batchState.update {
            it.copy(entries = it.entries.filterNot { item -> item.id == id }, savedToHistory = false)
        }
        calculateBatch()
    }

    fun updateBatchSpeed(input: String, unit: SpeedUnit) {
        _batchState.update { it.copy(speedInput = input, speedUnit = unit, savedToHistory = false) }
        calculateBatch()
    }

    fun updateBatchMode(mode: BatchMode) {
        _batchState.update { it.copy(mode = mode, savedToHistory = false) }
        calculateBatch()
    }

    fun updateBatchEfficiency(percent: Int) {
        _batchState.update { it.copy(efficiencyPercent = percent.coerceIn(1, 100), savedToHistory = false) }
        calculateBatch()
    }

    fun calculateBatch(unitSystemOverride: UnitSystem? = null) {
        val state = _batchState.value
        val speed = DownloadCalculatorEngine.parsePositiveDecimal(state.speedInput)
        if (speed == null) {
            _batchState.update { it.copy(result = null, errorMessage = "Enter a valid speed greater than 0.") }
            return
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateBatchDownload(
            entries = state.entries,
            speed = speed,
            speedUnit = state.speedUnit,
            unitSystem = sys,
            mode = state.mode,
            efficiencyPercent = state.efficiencyPercent
        ).onSuccess { res ->
            _batchState.update { it.copy(result = res, errorMessage = null) }
        }.onFailure { err ->
            _batchState.update { it.copy(result = null, errorMessage = err.message) }
        }
    }

    fun saveBatchToHistory() {
        val state = _batchState.value
        val res = state.result ?: return
        val prefs = preferences.value
        saveModeHistory(
            mode = CalculationMode.BATCH,
            fileSizeSummary = "${res.fileResults.size} files (${NumberFormatter.formatFileSizeFromBits(res.totalSizeBits, prefs.unitSystem, prefs.numberFormat)})",
            speedSummary = "${state.speedInput} ${state.speedUnit.symbol} (${state.mode.displayName})",
            durationSummary = res.totalDuration.toReadableSentence()
        )
        _batchState.update { it.copy(savedToHistory = true) }
    }

    // --- Speed Fluctuation Simulator ---

    fun updateSimulatorInputs(
        fileSize: String = _simulatorState.value.fileSizeInput,
        fileUnit: FileSizeUnit = _simulatorState.value.fileSizeUnit,
        minSpeed: String = _simulatorState.value.minSpeedInput,
        minUnit: SpeedUnit = _simulatorState.value.minSpeedUnit,
        avgSpeed: String = _simulatorState.value.avgSpeedInput,
        avgUnit: SpeedUnit = _simulatorState.value.avgSpeedUnit,
        maxSpeed: String = _simulatorState.value.maxSpeedInput,
        maxUnit: SpeedUnit = _simulatorState.value.maxSpeedUnit,
        profile: FluctuationProfile = _simulatorState.value.profile,
        seedInput: String = _simulatorState.value.seedInput,
        useAdvanced: Boolean = _simulatorState.value.useAdvancedModel
    ) {
        _simulatorState.update {
            it.copy(
                fileSizeInput = fileSize,
                fileSizeUnit = fileUnit,
                minSpeedInput = minSpeed,
                minSpeedUnit = minUnit,
                avgSpeedInput = avgSpeed,
                avgSpeedUnit = avgUnit,
                maxSpeedInput = maxSpeed,
                maxSpeedUnit = maxUnit,
                profile = profile,
                seedInput = seedInput,
                useAdvancedModel = useAdvanced,
                savedToHistory = false
            )
        }
    }

    fun runSimulation(unitSystemOverride: UnitSystem? = null) {
        val state = _simulatorState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        val minS = DownloadCalculatorEngine.parsePositiveDecimal(state.minSpeedInput)
        val avgS = DownloadCalculatorEngine.parsePositiveDecimal(state.avgSpeedInput)
        val maxS = DownloadCalculatorEngine.parsePositiveDecimal(state.maxSpeedInput)
        if (fileSize == null || minS == null || avgS == null || maxS == null) {
            _simulatorState.update {
                it.copy(result = null, errorMessage = "Enter valid positive numbers for file size and min/avg/max speeds.")
            }
            return
        }
        val seed = state.seedInput.trim().toLongOrNull() ?: 42L
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.simulateSpeedFluctuation(
            fileSize = fileSize,
            fileSizeUnit = state.fileSizeUnit,
            minSpeed = minS,
            minUnit = state.minSpeedUnit,
            avgSpeed = avgS,
            avgUnit = state.avgSpeedUnit,
            maxSpeed = maxS,
            maxUnit = state.maxSpeedUnit,
            unitSystem = sys,
            profile = state.profile,
            seed = seed
        ).onSuccess { res ->
            _simulatorState.update { it.copy(result = res, errorMessage = null) }
        }.onFailure { err ->
            _simulatorState.update { it.copy(result = null, errorMessage = err.message) }
        }
    }

    fun saveSimulationToHistory() {
        val state = _simulatorState.value
        val res = state.result ?: return
        val prefs = preferences.value
        saveModeHistory(
            mode = CalculationMode.SIMULATOR,
            fileSizeSummary = "${state.fileSizeInput} ${state.fileSizeUnit.displaySymbol(prefs.unitSystem)}",
            speedSummary = "${NumberFormatter.formatDecimal(res.averageSimulatedSpeedMbps, prefs.numberFormat)} Mbps avg (${res.profile.displayName})",
            durationSummary = res.simulatedDuration.toReadableSentence()
        )
        _simulatorState.update { it.copy(savedToHistory = true) }
    }

    // --- Speed Converter ---

    fun updateConverterInput(value: String, unit: SpeedUnit = _converterState.value.fromUnit) {
        _converterState.update { it.copy(valueInput = value, fromUnit = unit) }
        convertSpeed()
    }

    fun quickSwapMbpsAndMBps(toMBps: Boolean) {
        val targetUnit = if (toMBps) SpeedUnit.MBPS else SpeedUnit.MB_PER_SEC
        val currentVal = _converterState.value.valueInput.ifBlank { "100" }
        _converterState.update { it.copy(valueInput = currentVal, fromUnit = targetUnit) }
        convertSpeed()
    }

    fun convertSpeed() {
        val state = _converterState.value
        val value = DownloadCalculatorEngine.parseNonNegativeDecimal(state.valueInput)
        if (value == null) {
            _converterState.update { it.copy(conversions = emptyList(), errorMessage = "Enter a valid non-negative speed.") }
            return
        }
        val conversions = DownloadCalculatorEngine.convertAllSpeeds(value, state.fromUnit)
        _converterState.update { it.copy(conversions = conversions, errorMessage = null) }
    }

    // --- Pause & Resume Estimator ---

    fun updatePauseResume(
        originalSize: String = _pauseResumeState.value.originalSizeInput,
        originalUnit: FileSizeUnit = _pauseResumeState.value.originalUnit,
        downloadedSize: String = _pauseResumeState.value.downloadedSizeInput,
        downloadedUnit: FileSizeUnit = _pauseResumeState.value.downloadedUnit,
        speed: String = _pauseResumeState.value.speedInput,
        speedUnit: SpeedUnit = _pauseResumeState.value.speedUnit,
        efficiency: Int = _pauseResumeState.value.efficiencyPercent
    ) {
        _pauseResumeState.update {
            it.copy(
                originalSizeInput = originalSize,
                originalUnit = originalUnit,
                downloadedSizeInput = downloadedSize,
                downloadedUnit = downloadedUnit,
                speedInput = speed,
                speedUnit = speedUnit,
                efficiencyPercent = efficiency.coerceIn(1, 100),
                savedToHistory = false
            )
        }
        calculatePauseResume()
    }

    fun calculatePauseResume(unitSystemOverride: UnitSystem? = null) {
        val state = _pauseResumeState.value
        val orig = DownloadCalculatorEngine.parsePositiveDecimal(state.originalSizeInput)
        val down = DownloadCalculatorEngine.parseNonNegativeDecimal(state.downloadedSizeInput)
        val speed = DownloadCalculatorEngine.parsePositiveDecimal(state.speedInput)
        if (orig == null || down == null || speed == null) {
            _pauseResumeState.update { it.copy(result = null, errorMessage = "Enter valid values for file sizes and speed.") }
            return
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculatePauseResume(
            orig, state.originalUnit, down, state.downloadedUnit, speed, state.speedUnit, sys, state.efficiencyPercent
        ).onSuccess { res ->
            _pauseResumeState.update { it.copy(result = res, errorMessage = null) }
        }.onFailure { err ->
            _pauseResumeState.update { it.copy(result = null, errorMessage = err.message) }
        }
    }

    // --- Deadline Calculator ---

    fun updateDeadlineInputs(
        fileSize: String = _deadlineState.value.fileSizeInput,
        fileUnit: FileSizeUnit = _deadlineState.value.fileSizeUnit,
        hours: String = _deadlineState.value.deadlineHoursInput,
        minutes: String = _deadlineState.value.deadlineMinutesInput
    ) {
        _deadlineState.update {
            it.copy(
                fileSizeInput = fileSize,
                fileSizeUnit = fileUnit,
                deadlineHoursInput = hours,
                deadlineMinutesInput = minutes,
                savedToHistory = false
            )
        }
        calculateDeadline()
    }

    fun calculateDeadline(unitSystemOverride: UnitSystem? = null) {
        val state = _deadlineState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        val h = parseTimeField(state.deadlineHoursInput)
        val m = parseTimeField(state.deadlineMinutesInput)
        if (fileSize == null || h == null || m == null) {
            _deadlineState.update { it.copy(result = null, errorMessage = "Enter a valid file size and non-negative deadline time.") }
            return
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateRequiredSpeed(fileSize, state.fileSizeUnit, h, m, BigDecimal.ZERO, sys)
            .onSuccess { res ->
                _deadlineState.update { it.copy(result = res, errorMessage = null) }
            }.onFailure { err ->
                _deadlineState.update { it.copy(result = null, errorMessage = err.message) }
            }
    }

    // --- Comparison Mode ---

    fun updateComparisonFileSize(input: String, unit: FileSizeUnit) {
        _comparisonState.update { it.copy(fileSizeInput = input, fileSizeUnit = unit) }
        calculateComparison()
    }

    fun updateComparisonEfficiency(percent: Int) {
        _comparisonState.update { it.copy(efficiencyPercent = percent.coerceIn(1, 100)) }
        calculateComparison()
    }

    fun updateComparisonNewSpeed(value: String, unit: SpeedUnit) {
        _comparisonState.update { it.copy(newSpeedInput = value, newSpeedUnit = unit) }
    }

    fun addComparisonSpeed() {
        val state = _comparisonState.value
        if (DownloadCalculatorEngine.parsePositiveDecimal(state.newSpeedInput) == null) {
            _comparisonState.update { it.copy(errorMessage = "Enter a valid positive speed to compare.") }
            return
        }
        val item = ComparisonSpeedInput(
            id = UUID.randomUUID().toString(),
            value = state.newSpeedInput.trim(),
            unit = state.newSpeedUnit
        )
        _comparisonState.update {
            it.copy(speeds = it.speeds + item, newSpeedInput = "", errorMessage = null)
        }
        calculateComparison()
    }

    fun removeComparisonSpeed(id: String) {
        _comparisonState.update {
            it.copy(speeds = it.speeds.filterNot { s -> s.id == id })
        }
        calculateComparison()
    }

    fun calculateComparison(unitSystemOverride: UnitSystem? = null) {
        val state = _comparisonState.value
        val fileSize = DownloadCalculatorEngine.parsePositiveDecimal(state.fileSizeInput)
        if (fileSize == null) {
            _comparisonState.update { it.copy(rows = emptyList(), errorMessage = "Enter a valid file size greater than 0.") }
            return
        }
        val validTriples = state.speeds.mapNotNull { item ->
            DownloadCalculatorEngine.parsePositiveDecimal(item.value)?.let { v ->
                Triple(item.id, v, item.unit)
            }
        }
        val sys = unitSystemOverride ?: preferences.value.unitSystem
        DownloadCalculatorEngine.calculateComparison(
            fileSize = fileSize,
            fileSizeUnit = state.fileSizeUnit,
            speeds = validTriples,
            unitSystem = sys,
            efficiencyPercent = state.efficiencyPercent
        ).onSuccess { rows ->
            _comparisonState.update { it.copy(rows = rows, errorMessage = null) }
        }.onFailure { err ->
            _comparisonState.update { it.copy(rows = emptyList(), errorMessage = err.message) }
        }
    }

    // --- History Actions ---

    fun deleteHistoryEntry(id: String) {
        viewModelScope.launch { repository.deleteHistoryEntry(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun reuseHistoryEntry(entry: HistoryEntry): CalculationMode {
        if (entry.mode == CalculationMode.DOWNLOAD_TIME && entry.reuseFileSizeInput.isNotBlank()) {
            _mainState.update {
                it.copy(
                    fileSizeInput = entry.reuseFileSizeInput,
                    fileSizeUnit = entry.reuseFileSizeUnit,
                    speedInput = entry.reuseSpeedInput,
                    speedUnit = entry.reuseSpeedUnit,
                    efficiencyPercent = entry.reuseEfficiency,
                    errorMessage = null,
                    savedToHistory = false
                )
            }
            viewModelScope.launch {
                repository.setUnitSystem(entry.reuseUnitSystem)
                calculateMain(unitSystemOverride = entry.reuseUnitSystem)
            }
        }
        return entry.mode
    }

    private fun saveModeHistory(
        mode: CalculationMode,
        fileSizeSummary: String,
        speedSummary: String,
        durationSummary: String
    ) {
        val entry = HistoryEntry(
            id = UUID.randomUUID().toString(),
            timestampMillis = System.currentTimeMillis(),
            mode = mode,
            fileSizeSummary = fileSizeSummary,
            speedSummary = speedSummary,
            durationSummary = durationSummary
        )
        viewModelScope.launch { repository.addHistoryEntry(entry) }
    }

    private fun parseTimeField(raw: String): BigDecimal? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return BigDecimal.ZERO
        return DownloadCalculatorEngine.parseNonNegativeDecimal(trimmed)
    }
}
