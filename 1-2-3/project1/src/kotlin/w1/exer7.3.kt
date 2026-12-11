package exercise73

class Student(val name: String, val grades: List<Int>) {
    fun average(): Double = grades.average()
}

fun main() {
    val zahro = Student("Zahro", listOf(80, 85, 90))
    val ali = Student("Ali", listOf(70, 75, 80, 85))

    println("${zahro.name}: ${zahro.average()}")
    println("${ali.name}: ${ali.average()}")
}