package uz.ttpu.sideeffectslab.theory

// Corrected code for Part A (Questions 4, 5, 7, 11, 13 and 18).
// These functions are not used by the app screens. They are here so the
// answers are checked by the compiler.

import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Small fakes so the snippets compile
object HelloApi {
    suspend fun sendHello(userId: String) = delay(10)
}

class ChatViewModel {
    fun markOpened(userId: String) = Unit
}

suspend fun send() = delay(10)

// Question 4: userId is used in the effect, so it is the key.
@Composable
fun Hello(userId: String) {
    LaunchedEffect(userId) {
        HelloApi.sendHello(userId)
    }
}

// Question 5: launch from the callback with a remembered scope.
@Composable
fun HiButton(snackbarHostState: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    Button(onClick = {
        scope.launch {
            snackbarHostState.showSnackbar("Hi")
        }
    }) { Text("Press me") }
}

// Question 7: the observer is removed in onDispose.
@Composable
fun LifecycleLogger(lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current) {
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ -> /* ... */ }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

// Question 11: produceState built from remember + LaunchedEffect.
@Composable
fun <T> myProduceState(
    initialValue: T,
    key: Any?,
    producer: suspend MutableState<T>.() -> Unit
): State<T> {
    val result = remember { mutableStateOf(initialValue) }
    LaunchedEffect(key) {
        result.producer()
    }
    return result
}

// Question 13: a plain val, no derivedStateOf.
@Composable
fun FullName() {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    val fullNameCorrect = "$firstName $lastName"
    Text(fullNameCorrect)
}

// Question 18: the four bugs fixed.
@Composable
fun ChatScreen(userId: String, onClose: () -> Unit, viewModel: ChatViewModel) {
    val scope = rememberCoroutineScope()
    val owner = LocalLifecycleOwner.current
    val currentOnClose by rememberUpdatedState(onClose)

    // (1) not in the body: runs once, and again only for a new userId
    LaunchedEffect(userId) {
        viewModel.markOpened(userId)
    }
    // (2) the latest onClose is called after 5 seconds, the timer is not restarted
    LaunchedEffect(true) {
        delay(5_000)
        currentOnClose()
    }
    // (3) onDispose removes the observer
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ -> }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
        }
    }
    // (4) a callback uses the remembered scope, not LaunchedEffect
    Button(onClick = {
        scope.launch { send() }
    }) { Text("Send") }
}
