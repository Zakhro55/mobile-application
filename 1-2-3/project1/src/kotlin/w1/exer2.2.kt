fun printReceipt(item: String, price: Int) {
    val receipt = """
        Item: "$item"
        Price: ${'$'}$price
        Thank you for your purchase!
    """.trimIndent()

    println(receipt)
}

fun main() {
    printReceipt("Coffee", 5)
    printReceipt("Sandwich", 12)
}