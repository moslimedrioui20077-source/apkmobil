package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatterySnapshot
import com.example.data.DeviceHardwareSpecs
import com.example.data.DeviceTelemetryRepository
import com.example.data.HapticPattern
import com.example.data.NetworkState
import com.example.data.StorageSnapshot
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.domain.ExpressionEvaluator
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.ui.strings.AppLanguage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    DEVICE,
    FOCUS,
    TOOLS,
    SETTINGS
}

enum class ToolsSubTab {
    CALCULATOR,
    CONVERTER
}

enum class FocusMode(val durationMillis: Long) {
    FOCUS_25(25 * 60_000L),
    BREAK_5(5 * 60_000L),
    BREAK_15(15 * 60_000L),
    STOPWATCH(0L)
}

data class FocusUiState(
    val mode: FocusMode = FocusMode.FOCUS_25,
    val displayMillis: Long = FocusMode.FOCUS_25.durationMillis,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0,
    val laps: List<String> = emptyList()
) {
    val progress: Float
        get() = when (mode) {
            FocusMode.STOPWATCH -> ((displayMillis % 60_000L).toFloat() / 60_000f)
            else -> if (mode.durationMillis > 0L) {
                (displayMillis.toFloat() / mode.durationMillis.toFloat()).coerceIn(0f, 1f)
            } else 0f
        }
}

data class CalculatorUiState(
    val expression: String = "",
    val resultPreview: String = "0",
    val recentHistory: List<String> = emptyList(),
    val justEvaluated: Boolean = false
)

data class ConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val inputText: String = "1",
    val fromUnitId: String = "km",
    val toUnitId: String = "m"
) {
    val units get() = UnitConverterEngine.unitsFor(category)
    val fromUnit get() = units.firstOrNull { it.id == fromUnitId } ?: units.first()
    val toUnit get() = units.firstOrNull { it.id == toUnitId } ?: units.last()
    val convertedOutput: String
        get() {
            val numeric = inputText.toDoubleOrNull() ?: return "—"
            val result = UnitConverterEngine.convert(numeric, category, fromUnit, toUnit)
            return ExpressionEvaluator.formatNumber(result)
        }
}

class JawaliViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val telemetryRepo = DeviceTelemetryRepository(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    val battery: StateFlow<BatterySnapshot> = telemetryRepo.observeBattery().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BatterySnapshot()
    )

    val network: StateFlow<NetworkState> = telemetryRepo.observeNetwork().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NetworkState.OFFLINE
    )

    private val _storage = MutableStateFlow(telemetryRepo.readStorage())
    val storage: StateFlow<StorageSnapshot> = _storage.asStateFlow()

    val specs: DeviceHardwareSpecs = telemetryRepo.readDeviceSpecs()

    private val _selectedTab = MutableStateFlow(MainTab.DEVICE)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _toolsSubTab = MutableStateFlow(ToolsSubTab.CALCULATOR)
    val toolsSubTab: StateFlow<ToolsSubTab> = _toolsSubTab.asStateFlow()

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    private val _isHardwareLabOpen = MutableStateFlow(false)
    val isHardwareLabOpen: StateFlow<Boolean> = _isHardwareLabOpen.asStateFlow()

    private val _isScreenTestActive = MutableStateFlow(false)
    val isScreenTestActive: StateFlow<Boolean> = _isScreenTestActive.asStateFlow()

    private val _focusState = MutableStateFlow(FocusUiState())
    val focusState: StateFlow<FocusUiState> = _focusState.asStateFlow()

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _converterState = MutableStateFlow(ConverterUiState())
    val converterState: StateFlow<ConverterUiState> = _converterState.asStateFlow()

    private var timerJob: Job? = null

    fun selectTab(tab: MainTab) {
        tapHaptic()
        _selectedTab.value = tab
    }

    fun selectToolsSubTab(subTab: ToolsSubTab) {
        tapHaptic()
        _toolsSubTab.value = subTab
    }

    fun openToolShortcut(subTab: ToolsSubTab) {
        tapHaptic()
        _toolsSubTab.value = subTab
        _selectedTab.value = MainTab.TOOLS
    }

    fun refreshStorage() {
        _storage.value = telemetryRepo.readStorage()
    }

    fun toggleTorch() {
        if (!specs.hasFlashlight) return
        val next = !_isTorchOn.value
        if (telemetryRepo.setTorchEnabled(next)) {
            _isTorchOn.value = next
            tapHaptic()
        }
    }

    fun setHardwareLabOpen(open: Boolean) {
        tapHaptic()
        _isHardwareLabOpen.value = open
        if (!open) _isScreenTestActive.value = false
    }

    fun setScreenTestActive(active: Boolean) {
        tapHaptic()
        _isScreenTestActive.value = active
    }

    fun testHaptic(pattern: HapticPattern) {
        telemetryRepo.triggerHaptic(pattern)
    }

    private fun tapHaptic() {
        if (preferences.value.hapticsEnabled) {
            telemetryRepo.triggerHaptic(HapticPattern.TAP)
        }
    }

    // --- Focus & Stopwatch ---

    fun selectFocusMode(mode: FocusMode) {
        tapHaptic()
        timerJob?.cancel()
        _focusState.update {
            it.copy(
                mode = mode,
                displayMillis = mode.durationMillis,
                isRunning = false,
                laps = emptyList()
            )
        }
    }

    fun toggleFocusTimer() {
        tapHaptic()
        val current = _focusState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _focusState.update { it.copy(isRunning = false) }
        } else {
            _focusState.update { it.copy(isRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                var lastTick = System.currentTimeMillis()
                while (true) {
                    delay(100L)
                    val now = System.currentTimeMillis()
                    val delta = now - lastTick
                    lastTick = now
                    val state = _focusState.value
                    if (!state.isRunning) break

                    if (state.mode == FocusMode.STOPWATCH) {
                        _focusState.update { it.copy(displayMillis = it.displayMillis + delta) }
                    } else {
                        val remaining = (state.displayMillis - delta).coerceAtLeast(0L)
                        if (remaining == 0L) {
                            _focusState.update {
                                it.copy(
                                    displayMillis = it.mode.durationMillis,
                                    isRunning = false,
                                    completedSessions = if (it.mode == FocusMode.FOCUS_25) {
                                        it.completedSessions + 1
                                    } else {
                                        it.completedSessions
                                    }
                                )
                            }
                            if (preferences.value.hapticsEnabled) {
                                telemetryRepo.triggerHaptic(HapticPattern.ALERT)
                            }
                            break
                        } else {
                            _focusState.update { it.copy(displayMillis = remaining) }
                        }
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        tapHaptic()
        timerJob?.cancel()
        _focusState.update {
            it.copy(
                displayMillis = it.mode.durationMillis,
                isRunning = false,
                laps = emptyList()
            )
        }
    }

    fun recordStopwatchLap() {
        val state = _focusState.value
        if (state.mode != FocusMode.STOPWATCH || !state.isRunning) return
        tapHaptic()
        val formatted = formatTimerMillis(state.displayMillis, includeTenths = true)
        _focusState.update {
            it.copy(laps = listOf(formatted) + it.laps.take(19))
        }
    }

    // --- Calculator ---

    fun onCalcKey(key: String) {
        tapHaptic()
        val current = _calcState.value
        when (key) {
            "C" -> _calcState.value = current.copy(expression = "", resultPreview = "0", justEvaluated = false)
            "⌫" -> {
                val nextExpr = if (current.expression.isNotEmpty()) {
                    current.expression.dropLast(1)
                } else ""
                val preview = ExpressionEvaluator.evaluate(nextExpr) ?: if (nextExpr.isEmpty()) "0" else current.resultPreview
                _calcState.value = current.copy(expression = nextExpr, resultPreview = preview, justEvaluated = false)
            }
            "=" -> {
                val evaluated = ExpressionEvaluator.evaluate(current.expression)
                if (evaluated != null) {
                    val entry = "${current.expression} = $evaluated"
                    val nextHistory = if (current.expression != evaluated) {
                        listOf(entry) + current.recentHistory.take(5)
                    } else current.recentHistory
                    _calcState.value = current.copy(
                        expression = evaluated,
                        resultPreview = evaluated,
                        recentHistory = nextHistory,
                        justEvaluated = true
                    )
                }
            }
            "±" -> {
                val expr = current.expression
                if (expr.isNotEmpty()) {
                    val nextExpr = if (expr.startsWith("-")) expr.drop(1) else "-$expr"
                    val preview = ExpressionEvaluator.evaluate(nextExpr) ?: current.resultPreview
                    _calcState.value = current.copy(expression = nextExpr, resultPreview = preview, justEvaluated = false)
                }
            }
            else -> {
                val isOperator = key in listOf("+", "-", "×", "÷", "%")
                val baseExpr = if (current.justEvaluated && !isOperator) "" else current.expression
                val nextExpr = if (isOperator && baseExpr.isNotEmpty() && baseExpr.last().toString() in listOf("+", "-", "×", "÷")) {
                    baseExpr.dropLast(1) + key
                } else {
                    baseExpr + key
                }
                val preview = ExpressionEvaluator.evaluate(nextExpr) ?: current.resultPreview
                _calcState.value = current.copy(expression = nextExpr, resultPreview = preview, justEvaluated = false)
            }
        }
    }

    fun applyHistoryResult(entry: String) {
        tapHaptic()
        val value = entry.substringAfter("= ").trim()
        if (value.isNotEmpty()) {
            _calcState.update {
                it.copy(expression = value, resultPreview = value, justEvaluated = true)
            }
        }
    }

    // --- Unit Converter ---

    fun selectConverterCategory(category: UnitCategory) {
        tapHaptic()
        val units = UnitConverterEngine.unitsFor(category)
        _converterState.update {
            it.copy(
                category = category,
                fromUnitId = units.first().id,
                toUnitId = units.getOrElse(1) { units.first() }.id
            )
        }
    }

    fun updateConverterInput(text: String) {
        val filtered = buildString {
            var dotSeen = false
            text.forEachIndexed { idx, c ->
                when {
                    c.isDigit() -> append(c)
                    c == '.' && !dotSeen -> {
                        dotSeen = true
                        append(c)
                    }
                    c == '-' && idx == 0 -> append(c)
                }
            }
        }
        _converterState.update { it.copy(inputText = filtered) }
    }

    fun selectFromUnit(unitId: String) {
        tapHaptic()
        _converterState.update { it.copy(fromUnitId = unitId) }
    }

    fun selectToUnit(unitId: String) {
        tapHaptic()
        _converterState.update { it.copy(toUnitId = unitId) }
    }

    fun swapConverterUnits() {
        tapHaptic()
        _converterState.update {
            it.copy(fromUnitId = it.toUnitId, toUnitId = it.fromUnitId)
        }
    }

    // --- Preferences ---

    fun setLanguage(language: AppLanguage) {
        tapHaptic()
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        tapHaptic()
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
        if (enabled) telemetryRepo.triggerHaptic(HapticPattern.TAP)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        if (_isTorchOn.value) {
            telemetryRepo.setTorchEnabled(false)
        }
    }

    companion object {
        fun formatTimerMillis(millis: Long, includeTenths: Boolean = false): String {
            val totalSeconds = millis / 1000L
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return if (includeTenths) {
                val tenths = (millis % 1000L) / 100L
                "%02d:%02d.%d".format(minutes, seconds, tenths)
            } else {
                "%02d:%02d".format(minutes, seconds)
            }
        }
    }
}
