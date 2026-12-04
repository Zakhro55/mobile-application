fun absoluteValue(x: Int): Int = if (x < 0) -x else x

fun main() {
    println(absoluteValue(-7))
    println(absoluteValue(4))
    println(absoluteValue(0))
}