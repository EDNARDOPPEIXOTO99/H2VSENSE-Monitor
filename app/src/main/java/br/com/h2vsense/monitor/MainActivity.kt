package br.com.h2vsense.monitor

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.h2vsense.monitor.ui.MonitorViewModel
import br.com.h2vsense.monitor.ui.screens.HistoryScreen
import br.com.h2vsense.monitor.ui.screens.MonitorScreen
import br.com.h2vsense.monitor.ui.screens.SettingsScreen
import br.com.h2vsense.monitor.ui.theme.H2VSENSETheme

private const val DANGER_VIBRATION_MILLIS = 500L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            H2VSENSETheme {
                H2VSENSEApp()
            }
        }
    }
}

private enum class Tab(val title: String, val icon: ImageVector) {
    MONITOR("Monitor", Icons.Filled.Home),
    HISTORICO("Histórico", Icons.Filled.List),
    AJUSTES("Ajustes", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun H2VSENSEApp(viewModel: MonitorViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val tab = Tab.entries[selected]

    LaunchedEffect(state.pendingDangerVibration) {
        if (state.pendingDangerVibration) {
            vibrateOnDanger(context)
            viewModel.consumeDangerVibration()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("H2VSENSE Monitor") }) },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEachIndexed { index, t ->
                    NavigationBarItem(
                        selected = index == selected,
                        onClick = { selected = index },
                        icon = { Icon(t.icon, contentDescription = t.title) },
                        label = { Text(t.title) }
                    )
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (tab) {
            Tab.MONITOR -> MonitorScreen(state, viewModel::toggle, modifier)
            Tab.HISTORICO -> HistoryScreen(state.history, viewModel::clearHistory, modifier)
            Tab.AJUSTES -> SettingsScreen(
                state = state,
                onThresholdsChange = viewModel::updateThresholds,
                onIntervalChange = viewModel::updateInterval,
                modifier = modifier
            )
        }
    }
}

private fun vibrateOnDanger(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }
    if (vibrator?.hasVibrator() == true) {
        vibrator.vibrate(
            VibrationEffect.createOneShot(DANGER_VIBRATION_MILLIS, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}
