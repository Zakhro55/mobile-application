package uz.ttpu.sideeffectslab.task6

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import uz.ttpu.sideeffectslab.common.CounterLabel
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.common.TitleBar

private const val TAG = "Task6ProduceState"

sealed interface Result {
    data object Loading : Result
    data class Success(val image: String) : Result
    data object Error : Result
}

class FakeImageRepository {
    suspend fun load(url: String): Result {
        delay(500)
        return if (url.endsWith(".png")) Result.Success("image from $url") else Result.Error
    }
}

// A composable that returns a value starts with a lowercase letter.
@Composable
fun loadNetworkImage(url: String, imageRepository: FakeImageRepository): State<Result> {
    // If url or imageRepository changes, the running producer is cancelled and started again
    return produceState<Result>(initialValue = Result.Loading, url, imageRepository) {
        Log.d(TAG, "producer started for $url")
        // produceState keeps the same State when the key changes, so without this line the
        // old image stayed on screen until the new result came (I saw Success -> Error, no Loading).
        value = Result.Loading
        try {
            val result = imageRepository.load(url)
            value = result
            Log.d(TAG, "value = $result")

            // Experiment: the same value again. The State conflates it, so no recomposition.
            delay(1000)
            value = result
            Log.d(TAG, "set the same value again")

            // Keep the producer alive like a real subscription, so we can see it cancelled.
            awaitCancellation()
        } finally {
            Log.d(TAG, "finally: producer for $url stopped")
        }
    }
}

private val urls = listOf("cat.png", "dog.png", "notes.txt")

@Composable
fun ProduceStateScreen() {
    val repository = remember { FakeImageRepository() }
    var url by rememberSaveable { mutableStateOf(urls[0]) }
    var showImage by rememberSaveable { mutableStateOf(true) }

    Scaffold(topBar = { TitleBar(Screen.ProduceState.title) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                urls.forEach { item ->
                    FilterChip(
                        selected = url == item,
                        onClick = { url = item },
                        label = { Text(item) },
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Show the image box", Modifier.weight(1f))
                Switch(checked = showImage, onCheckedChange = { showImage = it })
            }
            if (showImage) {
                ImageBox(url, repository)
            }
        }
    }
}

@Composable
fun ImageBox(url: String, repository: FakeImageRepository) {
    val image by loadNetworkImage(url, repository)
    // Read the state here in the body, so ImageBox itself recomposes on every new value
    // (when it was read only inside Card, the SideEffect below counted the wrong scope).
    val result = image
    val recompositions = remember { mutableIntStateOf(0) }
    SideEffect {
        recompositions.intValue++
        Log.d(TAG, "ImageBox recomposition ${recompositions.intValue}: $result")
    }

    Card {
        Column(Modifier.padding(16.dp)) {
            when (result) {
                Result.Loading -> {
                    CircularProgressIndicator()
                    Text("Loading $url")
                }
                is Result.Success -> Text("Success: ${result.image}")
                Result.Error -> Text("Error: $url is not an image")
            }
            CounterLabel("ImageBox recompositions", recompositions)
        }
    }
}
