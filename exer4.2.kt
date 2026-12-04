fun main() {
    val menu: Map<String, Int> = mapOf(
        "Coffee" to 15000,
        "Tea" to 8000,
        "Sandwich" to 25000,
        "Cake" to 18000
    )

    for ((name, price) in menu) {
        println("$name costs $price")
    }

    println("Total: ${menu.values.sum()}")
    println("Cheapest: ${menu.minBy { it.value }.key}")
    println("Most expensive: ${menu.maxBy { it.value }.key}")
}