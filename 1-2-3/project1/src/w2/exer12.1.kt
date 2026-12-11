fun buildGreeting(action: StringBuilder.() -> Unit): String {
    val builder = StringBuilder()
    builder.action()
    return builder.toString()
}

fun main() {
    val greeting = buildGreeting {
        append("Salom, ")
        append("Zahro!")
        append(" Kotlin darsiga xush kelibsan.")
    }

    println(greeting)
}