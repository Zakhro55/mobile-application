fun String.shout(): String = this.uppercase() + "!!!"

fun main() {
    println("hello".shout())
    println("kotlin is fun".shout())
}