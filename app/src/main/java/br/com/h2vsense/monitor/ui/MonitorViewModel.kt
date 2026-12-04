package br.com.h2vsense.monitor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.h2vsense.monitor.data.AlertClassifier
import br.com.h2vsense.monitor.data.AlertLevel
import br.com.h2vsense.monitor.data.SensorReading
import br.com.h2vsense.monitor.data.SensorSimulator
import br.com.h2vsense.monitor.data.SensorSource
import br.com.h2vsense.monitor.data.Thresholds
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado completo da interface. */
data class MonitorUiState(
    val current: SensorReading? = null,
    val history: List<SensorReading> = emptyList(),
    val thresholds: Thresholds = Thresholds(),
    val intervalMillis: Long = 1_000L,
    val isRunning: Boolean = false,
    val alertCount: Int = 0,
    val peakPpm: Double = 0.0,
    val pendingDangerVibration: Boolean = false
)

class MonitorViewModel(
    private val source: SensorSource = SensorSimulator(),
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _state = MutableStateFlow(MonitorUiState())
    val state: StateFlow<MonitorUiState> = _state.asStateFlow()

    private var job: Job? = null
    private var nextId = 0L

    init {
        start()
    }

    fun start() {
        if (job?.isActive == true) return
        _state.update { it.copy(isRunning = true) }
        job = viewModelScope.launch {
            source.readings(_state.value.intervalMillis).collect { ppm -> onNewValue(ppm) }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _state.update { it.copy(isRunning = false) }
    }

    fun toggle() = if (_state.value.isRunning) stop() else start()

    fun clearHistory() {
        _state.update { it.copy(history = emptyList(), alertCount = 0, peakPpm = 0.0) }
    }

    fun updateThresholds(warningPpm: Double, dangerPpm: Double) {
        if (dangerPpm <= warningPpm || warningPpm <= 0) return
        _state.update { it.copy(thresholds = Thresholds(warningPpm, dangerPpm)) }
    }

    fun updateInterval(intervalMillis: Long) {
        _state.update { it.copy(intervalMillis = intervalMillis.coerceIn(250L, 5_000L)) }
        if (_state.value.isRunning) {
            stop()
            start()
        }
    }

    fun consumeDangerVibration() {
        _state.update { it.copy(pendingDangerVibration = false) }
    }

    internal fun onNewValue(ppm: Double) {
        _state.update { s ->
            val level = AlertClassifier.classify(ppm, s.thresholds)
            val reading = SensorReading(nextId++, ppm, clock(), level)
            val previousLevel = s.current?.level ?: AlertLevel.NORMAL
            // Conta um novo alerta só quando o nível sobe de NORMAL para ATENÇÃO/PERIGO.
            val newAlert = previousLevel == AlertLevel.NORMAL && level != AlertLevel.NORMAL
            // Dispara vibração apenas na transição de entrada para PERIGO.
            val enteredDanger = previousLevel != AlertLevel.PERIGO && level == AlertLevel.PERIGO
            s.copy(
                current = reading,
                history = (listOf(reading) + s.history).take(MAX_HISTORY),
                alertCount = s.alertCount + if (newAlert) 1 else 0,
                peakPpm = maxOf(s.peakPpm, ppm),
                pendingDangerVibration = s.pendingDangerVibration || enteredDanger
            )
        }
    }

    companion object {
        const val MAX_HISTORY = 100
    }
}
