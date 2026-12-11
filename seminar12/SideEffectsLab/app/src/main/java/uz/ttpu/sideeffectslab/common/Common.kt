package uz.ttpu.sideeffectslab.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Screen(val title: String) {
    Menu("SideEffectsLab"),
    Splash("Task 1. Splash screen"),
    Snackbar("Task 2. Snackbar button"),
    Info("Another screen"),
    Lifecycle("Task 3. Lifecycle logger"),
    Analytics("Task 4. SideEffect and analytics"),
    Scroll("Task 5. Scroll"),
    ProduceState("Task 6. produceState"),
}

@Composable
fun TitleBar(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
}

@Composable
fun MenuScreen(onOpen: (Screen) -> Unit) {
    Scaffold(topBar = { TitleBar("SideEffectsLab") }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Screen.entries
                .filter { it != Screen.Menu && it != Screen.Info }
                .forEach { screen ->
                    Button(onClick = { onOpen(screen) }, modifier = Modifier.fillMaxWidth()) {
                        Text(screen.title)
                    }
                }
        }
    }
}

// Shows a counter that is written from a SideEffect. The value is read here,
// in a separate composable, so writing it does not recompose the caller again
// (otherwise the SideEffect would cause an endless loop).
@Composable
fun CounterLabel(label: String, counter: MutableIntState) {
    Text("$label: ${counter.intValue}")
}
