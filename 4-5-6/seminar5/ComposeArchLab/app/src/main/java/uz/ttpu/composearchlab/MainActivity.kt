package uz.ttpu.composearchlab

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.ttpu.composearchlab.ui.taste.TastePickerRoute
import uz.ttpu.composearchlab.ui.theme.ComposeArchLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeArchLabTheme {
                // Earlier screens: NameScreen (Tasks 2-3), NewsScreen (Task 4), SignInRoute (Tasks 6-9).
                TastePickerRoute()
            }
        }
    }
}

// ---------- Tasks 2-3: state and state hoisting ----------

// Stateful: owns the state and passes it down; receives changes through the lambda.
@Composable
fun NameScreen(modifier: Modifier = Modifier) {
    // rememberSaveable also saves the value in the Activity Bundle, so it is restored after the Activity is recreated on rotation.
    var name by rememberSaveable { mutableStateOf("") }

    Column(modifier.padding(24.dp)) {
        NameField(name = name, onNameChange = { name = it })
        Text("Hello, $name!")
    }
}

// Stateless: state comes down as a parameter, events go up as a lambda.
@Composable
fun NameField(name: String, onNameChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Name") },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun NameFieldPreview() {
    NameField(name = "Amin", onNameChange = {})
}

// ---------- Task 4: give composables only what they need ----------

data class News(val title: String, val subtitle: String, val views: Int)

// Header(title, subtitle) is the better design: it gets only the data it shows,
// so Compose skips it when views changes; Header(news) recomposes on every change of News.
// Group many parameters into a class when they always change together and form one
// concept (e.g. an Address or a UI state), or when the list of parameters becomes too long.
@Composable
fun Header(news: News) {
    SideEffect { Log.d("Recompose", "Header(news)") }
    Column {
        Text(news.title)
        Text(news.subtitle)
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    SideEffect { Log.d("Recompose", "Header(title, subtitle)") }
    Column {
        Text(title)
        Text(subtitle)
    }
}

@Composable
fun NewsScreen(modifier: Modifier = Modifier) {
    var news by remember {
        mutableStateOf(News("Compose is declarative", "State in, UI out", views = 0))
    }
    Column(modifier.padding(24.dp)) {
        Header(news)
        Header(news.title, news.subtitle)
        Text("Views: ${news.views}")
        Button(onClick = { news = news.copy(views = news.views + 1) }) {
            Text("Add view")
        }
    }
}
