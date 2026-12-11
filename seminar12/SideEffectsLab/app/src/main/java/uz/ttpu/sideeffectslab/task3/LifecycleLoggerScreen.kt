package uz.ttpu.sideeffectslab.task3

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task3Lifecycle"

// Counts how many times the observer was added and removed, to compare them on screen.
object ObserverStats {
    var added by mutableIntStateOf(0)
    var removed by mutableIntStateOf(0)
}

@Composable
fun LifecycleLoggerScreen() {
    var showLogger by rememberSaveable { mutableStateOf(true) }

    Scaffold(topBar = { TitleBar(Screen.Lifecycle.title) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Show the logger", Modifier.weight(1f))
                Switch(checked = showLogger, onCheckedChange = { showLogger = it })
            }
            Text("addObserver: ${ObserverStats.added}   removeObserver: ${ObserverStats.removed}")
            if (showLogger) {
                LifecycleLogger()
            }
        }
    }
}

@Composable
fun LifecycleLogger(lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current) {
    // lifecycleOwner is the key: a new owner means the old observer must be removed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> Log.d(TAG, "ON_START")
                Lifecycle.Event.ON_STOP -> Log.d(TAG, "ON_STOP")
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        ObserverStats.added++
        Log.d(TAG, "addObserver (${ObserverStats.added})")

        // onDispose must be the last statement, otherwise the code does not compile
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            ObserverStats.removed++
            Log.d(TAG, "removeObserver (${ObserverStats.removed})")
        }
    }

    Card(Modifier.padding(top = 12.dp)) {
        Text(
            "The logger is in the Composition. Press Home and open the app again to see ON_STOP and ON_START.",
            Modifier.padding(16.dp),
        )
    }
}
