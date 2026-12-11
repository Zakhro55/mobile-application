fun main() {
    val names = listOf("Ali", "Malika", "Ali", "Zahro", "Malika")
    val uniqueNames = names.toSet()
    val attendance: Map<String, Boolean> = uniqueNames.associateWith { true }

    println(attendance)
    println("Students present: ${attendance.size}")
}