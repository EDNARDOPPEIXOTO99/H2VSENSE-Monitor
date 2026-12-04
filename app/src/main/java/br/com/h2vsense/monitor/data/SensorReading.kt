package br.com.h2vsense.monitor.data

/** Nível de alerta de uma leitura de hidrogênio. */
enum class AlertLevel(val label: String) {
    NORMAL("Normal"),
    ATENCAO("Atenção"),
    PERIGO("Perigo")
}

/** Uma leitura do sensor de H2, em ppm (partes por milhão). */
data class SensorReading(
    val id: Long,
    val ppm: Double,
    val timestampMillis: Long,
    val level: AlertLevel
)

/** Limiares de alarme configuráveis pelo usuário. */
data class Thresholds(
    val warningPpm: Double = 1_000.0,
    val dangerPpm: Double = 4_000.0
) {
    init {
        require(warningPpm > 0) { "O limiar de atenção deve ser positivo" }
        require(dangerPpm > warningPpm) { "O limiar de perigo deve ser maior que o de atenção" }
    }
}

/**
 * Classifica uma leitura conforme os limiares.
 * Referência: o limite inferior de explosividade (LIE) do H2 é 4% vol = 40.000 ppm;
 * o padrão de 4.000 ppm para "Perigo" corresponde a 10% do LIE.
 */
object AlertClassifier {
    fun classify(ppm: Double, thresholds: Thresholds): AlertLevel = when {
        ppm >= thresholds.dangerPpm -> AlertLevel.PERIGO
        ppm >= thresholds.warningPpm -> AlertLevel.ATENCAO
        else -> AlertLevel.NORMAL
    }

    /** Percentual do LIE do hidrogênio (40.000 ppm). */
    fun percentOfLel(ppm: Double): Double = ppm / 40_000.0 * 100.0
}
