package exercise71

class Book(val title: String, val author: String, val pages: Int)

fun main() {
    val firstBook = Book("Shum bola", "G‘afur G‘ulom", 160)
    val secondBook = Book("O‘tkan kunlar", "Abdulla Qodiriy", 320)

    println("${firstBook.title} — ${firstBook.author}")
    println("${secondBook.title} — ${secondBook.author}")
}