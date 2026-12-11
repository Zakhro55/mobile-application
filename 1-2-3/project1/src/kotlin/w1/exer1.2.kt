fun main() {
    val price = 3000
    var stock = 10
    var totalCollected = 0

    repeat(3) {
        stock -= 1
        totalCollected += price
        println("Stock: $stock, Total: $totalCollected")
    }

    println("Grand total: $totalCollected")
}