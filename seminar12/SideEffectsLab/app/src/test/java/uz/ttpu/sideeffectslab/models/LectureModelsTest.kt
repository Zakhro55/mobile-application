package uz.ttpu.sideeffectslab.models

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream

// The small models from Lecture 13, run as unit tests.
// Each test prints the model output and checks it.

private fun captureOutput(block: () -> Unit): List<String> {
    val original = System.out
    val buffer = ByteArrayOutputStream()
    System.setOut(PrintStream(buffer, true))
    try {
        block()
    } finally {
        System.setOut(original)
    }
    val lines = buffer.toString().trimEnd().lines()
    lines.forEach { println(it) }
    return lines
}

// Question 3: MiniComposition
class MiniComposition(private val scope: CoroutineScope) {
    private var key: Any? = null
    private var job: Job? = null

    fun launchedEffect(newKey: Any?, block: suspend () -> Unit) {
        if (job != null && key == newKey) return
        job?.cancel(); key = newKey
        job = scope.launch { block() }
    }

    fun leave() { job?.cancel() }
}

suspend fun pulse(rate: Long) = try {
    while (true) { delay(rate); println("pulse after $rate ms") }
} finally { println("effect($rate) cancelled") }

// Question 6: rememberUpdatedState
class StateRef<T>(var value: T)

// Question 8: MiniDisposable
class MiniDisposable {
    private var key: Any? = null
    private var dispose: (() -> Unit)? = null

    fun disposableEffect(newKey: Any, effect: () -> (() -> Unit)) {
        if (dispose != null && key == newKey) return
        dispose?.invoke()
        key = newKey; dispose = effect()
    }

    fun leave() { dispose?.invoke(); dispose = null }
}

// Question 10: produceState model
sealed interface Result {
    data object Loading : Result
    data class Success(val image: String) : Result
    data object Error : Result
}

class MiniState(initial: Result) {
    var recompositions = 0
    var value: Result = initial
        set(v) { if (v != field) { field = v; recompositions++; println("  recompose: $v") } }
}

suspend fun load(url: String) = delay(50).let { if (url.endsWith(".png")) "bytes" else null }

// Question 16: keys model
class Effect(val name: String) {
    private var keys: List<Any?>? = null
    var runs = 0
    fun run(vararg newKeys: Any?) {
        if (keys == newKeys.toList()) return
        keys = newKeys.toList(); runs++
    }
}

class LectureModelsTest {

    // runTest uses virtual time, so the delays are exact and the output is always the same.
    // With real time (runBlocking) the 50 ms pulse sometimes printed only once.
    @Test
    fun q3_mini_composition() {
        val out = captureOutput {
            runTest {
                val comp = MiniComposition(this)
                comp.launchedEffect(100) { pulse(100) }
                delay(250)
                comp.launchedEffect(100) { pulse(100) }
                comp.launchedEffect(50) { pulse(50) }
                delay(120)
                comp.leave()
            }
        }
        assertEquals(
            listOf(
                "pulse after 100 ms", "pulse after 100 ms", "effect(100) cancelled",
                "pulse after 50 ms", "pulse after 50 ms", "effect(50) cancelled",
            ),
            out,
        )
    }

    @Test
    fun q6_updated_state() {
        val out = captureOutput {
            runBlocking {
                var onTimeout = { println("onTimeout v1") }
                val current = StateRef(onTimeout)
                val captured = onTimeout
                val effect = launch {
                    delay(100)
                    print("captured      -> "); captured()
                    print("updatedState  -> "); current.value()
                }
                onTimeout = { println("onTimeout v3") }
                current.value = onTimeout
                effect.join()
            }
        }
        assertEquals(listOf("captured      -> onTimeout v1", "updatedState  -> onTimeout v3"), out)
    }

    @Test
    fun q8_mini_disposable() {
        val out = captureOutput {
            val comp = MiniDisposable()
            fun screen(owner: String) = comp.disposableEffect(owner) {
                println("$owner.addObserver(observer)")
                val onDispose = { println("$owner.removeObserver(observer)") }
                onDispose
            }
            screen("A"); screen("A")
            screen("B")
            comp.leave()
        }
        assertEquals(
            listOf(
                "A.addObserver(observer)", "A.removeObserver(observer)",
                "B.addObserver(observer)", "B.removeObserver(observer)",
            ),
            out,
        )
    }

    @Test
    fun q9_side_effect_attempts() {
        fun setUserProperty() = println("  analytics.userType = premium")
        fun attempt(n: Int, commits: Boolean, direct: Boolean) {
            val how = if (direct) "direct call" else "SideEffect"
            println("attempt $n ($how), commits=$commits")
            val pending = mutableListOf<() -> Unit>()
            if (direct) setUserProperty() else pending += ::setUserProperty
            if (commits) pending.forEach { it() }
        }
        val out = captureOutput {
            attempt(1, commits = false, direct = true)
            attempt(2, commits = false, direct = false)
            attempt(3, commits = true, direct = false)
        }
        assertEquals(
            listOf(
                "attempt 1 (direct call), commits=false", "  analytics.userType = premium",
                "attempt 2 (SideEffect), commits=false",
                "attempt 3 (SideEffect), commits=true", "  analytics.userType = premium",
            ),
            out,
        )
    }

    @Test
    fun q10_produce_state_conflates() {
        val out = captureOutput {
            runBlocking {
                for (url in listOf("a.png", "b.txt")) {
                    val state = MiniState(Result.Loading)
                    println(url)
                    launch { state.value = load(url)?.let { Result.Success(it) } ?: Result.Error }
                    delay(100)
                    state.value = state.value
                    println("  recompositions: ${state.recompositions}")
                }
            }
        }
        assertEquals(
            listOf(
                "a.png", "  recompose: Success(image=bytes)", "  recompositions: 1",
                "b.txt", "  recompose: Error", "  recompositions: 1",
            ),
            out,
        )
    }

    @Test
    fun q12_derived_state_of_count() {
        val out = captureOutput {
            val scroll = listOf(0, 0, 1, 2, 3, 4, 5, 3, 1, 0)
            println("index         : $scroll")
            var prev = -1; var direct = 0
            var prevShow: Boolean? = null; var derived = 0
            for (index in scroll) {
                if (index != prev) { direct++; prev = index }
                val show = index > 0
                if (show != prevShow) { derived++; prevShow = show }
            }
            println("direct read   : $direct recompositions")
            println("derivedStateOf: $derived recompositions")
        }
        assertEquals("direct read   : 9 recompositions", out[1])
        assertEquals("derivedStateOf: 3 recompositions", out[2])
    }

    @Test
    fun q15_snapshot_flow_events() {
        val out = captureOutput {
            runBlocking {
                flowOf(0, 0, 1, 2, 5, 3, 0, 0, 1, 4)
                    .map { index -> index > 0 }
                    .distinctUntilChanged()
                    .onEach { println("distinct -> $it") }
                    .filter { it == true }
                    .collect { println("  sendScrolledPastFirstItemEvent()") }
            }
        }
        assertEquals(2, out.count { it.contains("sendScrolledPastFirstItemEvent") })
        assertEquals(6, out.size)
    }

    @Test
    fun q16_keys() {
        val out = captureOutput {
            val tooFew = Effect("keys = []")
            val exact = Effect("keys = [owner]")
            val tooMany = Effect("keys = [owner, tick]")
            var owner = "A"
            for (tick in 1..4) {
                if (tick == 3) owner = "B"
                tooFew.run(); exact.run(owner); tooMany.run(owner, tick)
            }
            for (e in listOf(tooFew, exact, tooMany)) {
                println("%-20s restarts: %d".format(e.name, e.runs))
            }
        }
        assertEquals(
            listOf(
                "keys = []            restarts: 1",
                "keys = [owner]       restarts: 2",
                "keys = [owner, tick] restarts: 4",
            ),
            out,
        )
    }
}
