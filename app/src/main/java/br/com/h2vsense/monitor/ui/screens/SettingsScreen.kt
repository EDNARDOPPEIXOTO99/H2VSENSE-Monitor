package br.com.h2vsense.monitor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.h2vsense.monitor.ui.MonitorUiState

@Composable
fun SettingsScreen(
    state: MonitorUiState,
    onThresholdsChange: (warning: Double, danger: Double) -> Unit,
    onIntervalChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val t = state.thresholds

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Limiares de alarme", style = MaterialTheme.typography.titleMedium)

        Text("Atenção: ${formatPpm(t.warningPpm)}")
        Slider(
            value = t.warningPpm.toFloat(),
            onValueChange = { v ->
                val warning = v.toDouble()
                onThresholdsChange(warning, maxOf(t.dangerPpm, warning + 100.0))
            },
            valueRange = 200f..8_000f
        )

        Text("Perigo: ${formatPpm(t.dangerPpm)}")
        Slider(
            value = t.dangerPpm.toFloat(),
            onValueChange = { v ->
                val danger = v.toDouble()
                if (danger > t.warningPpm) onThresholdsChange(t.warningPpm, danger)
            },
            valueRange = 500f..20_000f
        )

        Text(
            "Referência: o LIE do hidrogênio é 40.000 ppm (4% vol). " +
                "4.000 ppm equivalem a 10% do LIE.",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            "Intervalo de leitura: ${state.intervalMillis} ms",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
        Slider(
            value = state.intervalMillis.toFloat(),
            onValueChange = { onIntervalChange((it / 250f).toInt() * 250L) },
            valueRange = 250f..5_000f
        )

        Text(
            "Fonte de dados: simulador. Próximo passo: ler o ESP32 com sensor MQ-8 via HTTP/MQTT.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
