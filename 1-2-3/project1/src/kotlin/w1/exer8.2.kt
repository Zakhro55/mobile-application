fun describeString(maybeString: String?): String {
    if (maybeString == null || maybeString.length == 0) {
        return "empty or null"
    }
    return maybeString
}

fun describeStringElvis(maybeString: String?): String {
    return maybeString?.takeIf { it.isNotEmpty() } ?: "empty or null"
}

fun main() {
    for (text in listOf(null, "", "Salom")) {
        println("If: ${describeString(text)} | Elvis: ${describeStringElvis(text)}")
    }
}