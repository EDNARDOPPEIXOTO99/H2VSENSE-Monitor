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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test
    fun vibracaoDisparaApenasNaTransicaoParaPerigo() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })

        vm.onNewValue(100.0)    // NORMAL
        assertFalse(vm.state.value.pendingDangerVibration)

        vm.onNewValue(1_500.0)  // ATENCAO
        assertFalse(vm.state.value.pendingDangerVibration)

        vm.onNewValue(4_500.0)  // ATENCAO -> PERIGO
        assertTrue(vm.state.value.pendingDangerVibration)

        vm.consumeDangerVibration()
        assertFalse(vm.state.value.pendingDangerVibration)

        vm.onNewValue(5_000.0)  // PERIGO -> PERIGO (não deve vibrar novamente)
        assertFalse(vm.state.value.pendingDangerVibration)

        vm.onNewValue(1_200.0)  // PERIGO -> ATENCAO
        assertFalse(vm.state.value.pendingDangerVibration)

        vm.onNewValue(4_000.0)  // ATENCAO -> PERIGO (nova transição)
        assertTrue(vm.state.value.pendingDangerVibration)
    }

    @Test
    fun vibracaoDisparaQuandoPrimeiraLeituraJaEhPerigo() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })

        vm.onNewValue(4_500.0)  // inicial -> PERIGO
        assertTrue(vm.state.value.pendingDangerVibration)
    }

    @Test
    fun picoDaSessaoRegistraMaiorValorEEZeradoAoLimparHistorico() {
        val vm = MonitorViewModel(source = silentSource, clock = { 0L })
        assertEquals(0.0, vm.state.value.peakPpm, 0.0)

        vm.onNewValue(500.0)
        assertEquals(500.0, vm.state.value.peakPpm, 0.0)

        vm.onNewValue(3_200.0)
        assertEquals(3_200.0, vm.state.value.peakPpm, 0.0)

        vm.onNewValue(1_200.0)
        assertEquals(3_200.0, vm.state.value.peakPpm, 0.0)

        vm.clearHistory()
        assertEquals(0.0, vm.state.value.peakPpm, 0.0)

        vm.onNewValue(800.0)
        assertEquals(800.0, vm.state.value.peakPpm, 0.0)
    }
}
