package uz.ttpu.sideeffectslab.task1

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task1Splash"
const val SplashWaitTimeMillis = 2000L

@Composable
fun SplashTaskScreen() {
    var version by remember { mutableIntStateOf(0) }
    var capturedResult by remember { mutableStateOf<String?>(null) }
    var updatedResult by remember { mutableStateOf<String?>(null) }

    // The parent changes every 500 ms, so every recomposition passes a new onTimeout lambda.
    // It stops at v10 so we can also see what happens when the lambda stops changing.
    LaunchedEffect(Unit) {
        while (version < 10) {
            delay(500)
            version++
        }
    }

    // Copy the number into a val: the lambda keeps this number,
    // so an old lambda really prints an old version.
    val lambdaVersion = version

    Scaffold(topBar = { TitleBar(Screen.Splash.title) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Parent version: v$version", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Captured lambda")
                    if (capturedResult == null) {
                        CapturedLandingScreen(onTimeout = {
                            Log.d(TAG, "captured lambda called -> v$lambdaVersion")
                            capturedResult = "v$lambdaVersion"
                        })
                    } else {
                        Text("Called: $capturedResult")
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text("rememberUpdatedState")
                    if (updatedResult == null) {
                        LandingScreen(onTimeout = {
                            Log.d(TAG, "updated lambda called -> v$lambdaVersion")
                            updatedResult = "v$lambdaVersion"
                        })
                    } else {
                        Text("Called: $updatedResult")
                    }
                }
            }
        }
    }
}

// Wrong variant: the effect keeps the lambda from the first composition (stale).
@Composable
fun CapturedLandingScreen(onTimeout: () -> Unit) {
    LaunchedEffect(true) {
        Log.d(TAG, "captured: wait started")
        delay(SplashWaitTimeMillis)
        onTimeout()
    }
    SplashCard()
}

// Correct variant from the lecture.
// Experiment: with LaunchedEffect(onTimeout) the wait started again every 500 ms,
// because every new lambda is a new key and a new key cancels the running coroutine.
// The splash only finished after the parent stopped changing (v10). So onTimeout is
// not a key; rememberUpdatedState gives the latest lambda without a restart.
@Composable
fun LandingScreen(onTimeout: () -> Unit) {
    // Always refers to the latest onTimeout that LandingScreen was recomposed with
    val currentOnTimeout by rememberUpdatedState(onTimeout)

    // true as the key: the effect follows the life of LandingScreen and runs once
    LaunchedEffect(true) {
        Log.d(TAG, "updated: wait started")
        delay(SplashWaitTimeMillis)
        currentOnTimeout()
    }
    SplashCard()
}

@Composable
private fun SplashCard() {
    Card {
        Column(Modifier.padding(16.dp)) {
            CircularProgressIndicator()
            Text("Splash...", Modifier.padding(top = 8.dp))
        }
    }
}
