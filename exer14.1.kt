object AppConfig {
    val appName = "Mobile Practice"
    var isDebug = false

    fun toggleDebug() {
        isDebug = !isDebug
    }
}

fun main() {
    println("App: ${AppConfig.appName}")
    println("Debug: ${AppConfig.isDebug}")

    AppConfig.toggleDebug()
    println("Debug: ${AppConfig.isDebug}")
}