package exercise72

data class Book(val title: String, val author: String, val pages: Int)

fun main() {
    val firstBook = Book("Shum bola", "G‘afur G‘ulom", 160)
    println(firstBook)

    val secondBook = Book("Shum bola", "G‘afur G‘ulom", 160)
    println(firstBook == secondBook)

    val thirdBook = firstBook.copy(pages = 180)
    println(thirdBook)
}