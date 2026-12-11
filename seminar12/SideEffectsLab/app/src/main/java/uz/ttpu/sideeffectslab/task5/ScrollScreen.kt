package uz.ttpu.sideeffectslab.task5

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import uz.ttpu.sideeffectslab.common.CounterLabel
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task5Scroll"

@Composable
fun ScrollScreen() {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val events = remember { mutableIntStateOf(0) }

    // Compose State -> cold Flow. One event each time the user goes past item 0.
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { index -> index > 0 }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                events.intValue++
                Log.d(TAG, "analytics event ${events.intValue}: scrolled past the first item")
            }
    }

    val scrollToTop: () -> Unit = { scope.launch { listState.animateScrollToItem(0) } }

    Scaffold(topBar = { TitleBar(Screen.Scroll.title) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(100) { index ->
                    Text("Item $index", Modifier.fillMaxWidth().padding(16.dp))
                    HorizontalDivider()
                }
            }
            Column(Modifier.align(Alignment.TopEnd).padding(8.dp).width(190.dp)) {
                DerivedVariant(listState, scrollToTop)
                DirectVariant(listState, scrollToTop)
                Card(Modifier.padding(top = 4.dp)) {
                    Column(Modifier.padding(8.dp)) {
                        CounterLabel("Analytics events", events)
                    }
                }
            }
        }
    }
}

// Variant 1: derivedStateOf. This composable recomposes only when the Boolean flips.
@Composable
fun DerivedVariant(listState: LazyListState, onScrollToTop: () -> Unit) {
    val showButton by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    val recompositions = remember { mutableIntStateOf(0) }
    SideEffect {
        recompositions.intValue++
        Log.d(TAG, "derivedStateOf variant recomposition ${recompositions.intValue}")
    }
    VariantCard("derivedStateOf", showButton, recompositions, onScrollToTop)
}

// Variant 2: reads the index directly, so it recomposes on every index change.
@Composable
fun DirectVariant(listState: LazyListState, onScrollToTop: () -> Unit) {
    val showButton = listState.firstVisibleItemIndex > 0
    val recompositions = remember { mutableIntStateOf(0) }
    SideEffect {
        recompositions.intValue++
        Log.d(TAG, "direct read variant recomposition ${recompositions.intValue}")
    }
    VariantCard("direct read", showButton, recompositions, onScrollToTop)
}

@Composable
private fun VariantCard(
    title: String,
    showButton: Boolean,
    recompositions: MutableIntState,
    onScrollToTop: () -> Unit,
) {
    Card(Modifier.padding(top = 4.dp)) {
        Column(Modifier.padding(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            CounterLabel("Recompositions", recompositions)
            if (showButton) {
                Button(onClick = onScrollToTop) { Text("Scroll to top") }
            }
        }
    }
}
