package br.com.h2vsense.monitor.ui

import br.com.h2vsense.monitor.data.AlertLevel
import br.com.h2vsense.monitor.data.SensorSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MonitorViewModelTest {

    /** Fonte que não emite nada: os testes chamam onNewValue diretamente. */
    private val silentSource = object : SensorSource {
        override fun readings(intervalMillis: Long): Flow<Double> = emptyFlow()
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun contaAlertaApenasNaSubidaDeNivel() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })
        vm.onNewValue(100.0)    // normal
        vm.onNewValue(1_500.0)  // atenção -> conta 1
        vm.onNewValue(5_000.0)  // perigo (já estava em alerta) -> não conta
        vm.onNewValue(100.0)    // normal
        vm.onNewValue(4_500.0)  // perigo -> conta 2

        val s = vm.state.value
        assertEquals(2, s.alertCount)
        assertEquals(AlertLevel.PERIGO, s.current?.level)
        assertEquals(5, s.history.size)
    }

    @Test
    fun historicoTemLimite() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })
        repeat(MonitorViewModel.MAX_HISTORY + 20) { vm.onNewValue(100.0) }
        assertEquals(MonitorViewModel.MAX_HISTORY, vm.state.value.history.size)
    }

    @Test
    fun limiaresInvalidosSaoIgnorados() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })
        vm.updateThresholds(warningPpm = 3_000.0, dangerPpm = 2_000.0)
        assertEquals(1_000.0, vm.state.value.thresholds.warningPpm, 0.0)
    }
}
