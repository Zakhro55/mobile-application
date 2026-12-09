fun Int.isPrime(): Boolean {
    if (this < 2) return false

    for (divisor in 2 until this) {
        if (this % divisor == 0) return false
    }
    return true
}

fun main() {
    for (number in 2..20) {
        if (number.isPrime()) {
            println(number)
        }
    }
}