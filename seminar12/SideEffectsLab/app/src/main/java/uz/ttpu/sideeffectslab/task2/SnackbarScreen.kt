package uz.ttpu.sideeffectslab.task2

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task2Snackbar"

@Composable
fun SnackbarScreen(onOpenOtherScreen: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Scope bound to this screen. It is cancelled when the screen leaves the Composition.
    val scope = rememberCoroutineScope()
    var taps by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { TitleBar(Screen.Snackbar.title) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Taps: $taps")
            Button(onClick = {
                // LaunchedEffect would not compile here: onClick is a normal callback,
                // not a composable function. The work starts because the user did
                // something, so we launch it in the remembered scope.
                taps++
                val tapNumber = taps
                scope.launch {
                    Log.d(TAG, "tap $tapNumber: showSnackbar called")
                    try {
                        // showSnackbar suspends until the snackbar is dismissed
                        val result = snackbarHostState.showSnackbar("Message from tap $tapNumber")
                        Log.d(TAG, "tap $tapNumber: snackbar finished ($result)")
                    } catch (e: CancellationException) {
                        Log.d(TAG, "tap $tapNumber: cancelled because the screen left")
                        throw e
                    }
                }
            }) {
                Text("Show snackbar")
            }
            OutlinedButton(onClick = onOpenOtherScreen) {
                Text("Open another screen")
            }
        }
    }
}

@Composable
fun InfoScreen(onBack: () -> Unit) {
    Scaffold(topBar = { TitleBar(Screen.Info.title) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("The snackbar screen has left the Composition.")
            Button(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
                Text("Back to the snackbar screen")
            }
        }
    }
}
