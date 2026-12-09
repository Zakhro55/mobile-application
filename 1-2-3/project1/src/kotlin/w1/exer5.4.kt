fun main() {
    for (number in 1..30) {
        val result = when {
            number % 15 == 0 -> "FizzBuzz"
            number % 3 == 0 -> "Fizz"
            number % 5 == 0 -> "Buzz"
            else -> number.toString()
        }
        println(result)
    }
}