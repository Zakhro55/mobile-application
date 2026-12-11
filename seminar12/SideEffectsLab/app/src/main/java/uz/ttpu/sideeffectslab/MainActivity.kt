package uz.ttpu.sideeffectslab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import uz.ttpu.sideeffectslab.common.MenuScreen
import uz.ttpu.sideeffectslab.common.Screen
import uz.ttpu.sideeffectslab.task1.SplashTaskScreen
import uz.ttpu.sideeffectslab.task2.InfoScreen
import uz.ttpu.sideeffectslab.task2.SnackbarScreen
import uz.ttpu.sideeffectslab.task3.LifecycleLoggerScreen
import uz.ttpu.sideeffectslab.task4.AnalyticsScreen
import uz.ttpu.sideeffectslab.task5.ScrollScreen
import uz.ttpu.sideeffectslab.task6.ProduceStateScreen
import uz.ttpu.sideeffectslab.ui.theme.SideEffectsLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SideEffectsLabTheme {
                SideEffectsLabApp()
            }
        }
    }
}

@Composable
fun SideEffectsLabApp() {
    // Simple navigation with one state value. When the screen changes, the old
    // screen leaves the Composition, so its effects are cancelled or disposed.
    var screen by rememberSaveable { mutableStateOf(Screen.Menu) }

    BackHandler(enabled = screen != Screen.Menu) {
        screen = if (screen == Screen.Info) Screen.Snackbar else Screen.Menu
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            Screen.Menu -> MenuScreen(onOpen = { screen = it })
            Screen.Splash -> SplashTaskScreen()
            Screen.Snackbar -> SnackbarScreen(onOpenOtherScreen = { screen = Screen.Info })
            Screen.Info -> InfoScreen(onBack = { screen = Screen.Snackbar })
            Screen.Lifecycle -> LifecycleLoggerScreen()
            Screen.Analytics -> AnalyticsScreen()
            Screen.Scroll -> ScrollScreen()
            Screen.ProduceState -> ProduceStateScreen()
        }
    }
}
