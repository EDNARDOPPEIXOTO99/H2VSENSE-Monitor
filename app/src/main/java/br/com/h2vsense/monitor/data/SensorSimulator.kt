package br.com.h2vsense.monitor.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

/**
 * Fonte de dados do sensor. Nesta versão é um simulador; depois pode ser trocada
 * por uma implementação que lê o ESP32/MQ-8 via HTTP ou MQTT.
 */
interface SensorSource {
    fun readings(intervalMillis: Long): Flow<Double>
}

/**
 * Simula um sensor de H2: ruído em torno de uma linha de base e, de vez em quando,
 * um "vazamento" que sobe e depois dissipa.
 */
class SensorSimulator(
    private val random: Random = Random.Default,
    private val baselinePpm: Double = 150.0,
    private val leakChance: Double = 0.04
) : SensorSource {

    override fun readings(intervalMillis: Long): Flow<Double> = flow {
        var leakPpm = 0.0
        var leakGrowing = false
        while (true) {
            emit(nextValue(leakPpm))

            if (!leakGrowing && leakPpm < 1.0 && random.nextDouble() < leakChance) {
                leakGrowing = true
            }
            if (leakGrowing) {
                leakPpm += 400.0 + random.nextDouble() * 900.0
                if (leakPpm > 3_000.0 + random.nextDouble() * 3_000.0) leakGrowing = false
            } else {
                leakPpm *= 0.7 // dissipação
                if (leakPpm < 1.0) leakPpm = 0.0
            }
            delay(intervalMillis)
        }
    }

    internal fun nextValue(leakPpm: Double): Double {
        val noise = (random.nextDouble() - 0.5) * 60.0
        return (baselinePpm + noise + leakPpm).coerceAtLeast(0.0)
    }
}
