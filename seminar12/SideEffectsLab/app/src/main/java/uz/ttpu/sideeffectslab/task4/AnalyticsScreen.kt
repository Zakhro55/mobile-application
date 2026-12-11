package uz.ttpu.sideeffectslab.task4

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.ttpu.sideeffectslab.common.CounterLabel
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task4Analytics"

// A simple "analytics library" that Compose does not manage.
object Analytics {
    var userType: String = "unknown"
}

@Composable
fun AnalyticsScreen() {
    var userType by remember { mutableStateOf("free") }
    var otherTaps by remember { mutableIntStateOf(0) }
    val sideEffectRuns = remember { mutableIntStateOf(0) }

    Scaffold(topBar = { TitleBar(Screen.Analytics.title) }) { padding ->
        // The state is read inside this content lambda, so this lambda is the scope that recomposes.
        // First I put the SideEffect above Scaffold and it ran only once: that scope never recomposed.
        // Here it runs after every successful recomposition of this scope. It has no keys,
        // so it also runs when only otherTaps changed and userType is the same.
        // Lecture's attempt model: a discarded composition attempt never runs a SideEffect,
        // only a committed one does, so the library never gets a value from a failed attempt.
        SideEffect {
            Analytics.userType = userType
            sideEffectRuns.intValue++
            Log.d(TAG, "SideEffect run ${sideEffectRuns.intValue}: Analytics.userType = ${Analytics.userType}")
        }
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("userType state: $userType")
            // otherTaps is read here, in the same scope as the SideEffect
            Text("Unrelated taps: $otherTaps")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { userType = "free" }) { Text("Free") }
                Button(onClick = { userType = "premium" }) { Text("Premium") }
            }
            OutlinedButton(onClick = { otherTaps++ }) { Text("Unrelated tap") }
            CounterLabel("SideEffect runs", sideEffectRuns)
        }
    }
}
