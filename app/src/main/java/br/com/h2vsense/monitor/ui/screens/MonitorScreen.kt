package br.com.h2vsense.monitor.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.h2vsense.monitor.data.AlertClassifier
import br.com.h2vsense.monitor.data.AlertLevel
import br.com.h2vsense.monitor.data.SensorReading
import br.com.h2vsense.monitor.data.Thresholds
import br.com.h2vsense.monitor.ui.MonitorUiState
import br.com.h2vsense.monitor.ui.theme.StatusDanger
import br.com.h2vsense.monitor.ui.theme.StatusNormal
import br.com.h2vsense.monitor.ui.theme.StatusWarning
import java.util.Locale

fun AlertLevel.color(): Color = when (this) {
    AlertLevel.NORMAL -> StatusNormal
    AlertLevel.ATENCAO -> StatusWarning
    AlertLevel.PERIGO -> StatusDanger
}

fun formatPpm(ppm: Double): String = String.format(Locale("pt", "BR"), "%,.0f ppm", ppm)

@Composable
fun MonitorScreen(
    state: MonitorUiState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reading = state.current
    val level = reading?.level ?: AlertLevel.NORMAL
    val cardColor by animateColorAsState(level.color(), label = "corNivel")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Sensor MQ-8 · Planta Piloto H2V · Pecém", style = MaterialTheme.typography.titleMedium)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (level != AlertLevel.NORMAL) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.White)
                }
                Text(
                    text = reading?.let { formatPpm(it.ppm) } ?: "--",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = level.label.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                reading?.let {
                    Text(
                        text = String.format(
                            Locale("pt", "BR"), "%.1f%% do LIE",
                            AlertClassifier.percentOfLel(it.ppm)
                        ),
                        color = Color.White
                    )
                }
            }
        }

        Text("Últimas leituras", style = MaterialTheme.typography.titleSmall)
        PpmChart(
            readings = state.history.take(60).reversed(),
            thresholds = state.thresholds,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Alertas na sessão: ${state.alertCount}")
                Text("Pico da sessão: ${formatPpm(state.peakPpm)}")
            }
            if (state.isRunning) {
                OutlinedButton(onClick = onToggle) { Text("Pausar") }
            } else {
                Button(onClick = onToggle) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Retomar")
                }
            }
        }
    }
}

/** Gráfico de linha simples desenhado com Canvas, com as linhas de limiar tracejadas. */
@Composable
fun PpmChart(
    readings: List<SensorReading>,
    thresholds: Thresholds,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val axisColor = MaterialTheme.colorScheme.outline
    Canvas(modifier = modifier) {
        val maxPpm = maxOf(thresholds.dangerPpm * 1.25, readings.maxOfOrNull { it.ppm } ?: 0.0)
        fun yOf(ppm: Double) = size.height - (ppm / maxPpm * size.height).toFloat()

        drawLine(axisColor, Offset(0f, size.height), Offset(size.width, size.height), 2f)

        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
        listOf(thresholds.warningPpm to StatusWarning, thresholds.dangerPpm to StatusDanger)
            .forEach { (ppm, color) ->
                val y = yOf(ppm)
                drawLine(color, Offset(0f, y), Offset(size.width, y), 3f, pathEffect = dash)
            }

        if (readings.size >= 2) {
            val stepX = size.width / (readings.size - 1)
            val path = Path().apply {
                readings.forEachIndexed { i, r ->
                    val x = i * stepX
                    val y = yOf(r.ppm)
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(path, lineColor, style = Stroke(width = 4f))
        }
    }
}
