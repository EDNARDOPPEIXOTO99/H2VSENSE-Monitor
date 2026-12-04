package br.com.h2vsense.monitor.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AlertClassifierTest {

    private val thresholds = Thresholds(warningPpm = 1_000.0, dangerPpm = 4_000.0)

    @Test
    fun abaixoDoLimiarDeAtencao_eNormal() {
        assertEquals(AlertLevel.NORMAL, AlertClassifier.classify(999.0, thresholds))
    }

    @Test
    fun noLimiarDeAtencao_eAtencao() {
        assertEquals(AlertLevel.ATENCAO, AlertClassifier.classify(1_000.0, thresholds))
    }

    @Test
    fun noLimiarDePerigo_ePerigo() {
        assertEquals(AlertLevel.PERIGO, AlertClassifier.classify(4_000.0, thresholds))
    }

    @Test
    fun quatroMilPpm_saoDezPorCentoDoLie() {
        assertEquals(10.0, AlertClassifier.percentOfLel(4_000.0), 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun perigoMenorQueAtencao_eRejeitado() {
        Thresholds(warningPpm = 5_000.0, dangerPpm = 1_000.0)
    }

    @Test
    fun simuladorNuncaGeraValorNegativo() {
        val sim = SensorSimulator(random = Random(42), baselinePpm = 0.0)
        repeat(1_000) { assertTrue(sim.nextValue(0.0) >= 0.0) }
    }
}
