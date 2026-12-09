fun main() {
    val city: String = "Tashkent"
    var temperature: Double = 18.5
    println("$city: $temperature")

    temperature = 20.0
    println("$city: $temperature")

    // city = "Samarkand"
    // Error: 'val' cannot be reassigned.
}
