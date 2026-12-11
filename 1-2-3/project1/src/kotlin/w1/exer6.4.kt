fun digitSum(n: Int): Int {
    var remaining = n
    var sum = 0

    while (remaining > 0) {
        sum += remaining % 10
        remaining /= 10
    }

    return sum
}

fun main() {
    println(digitSum(1234))
    println(digitSum(507))
}