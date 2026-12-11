package exercise112

class Book(
    var title: String = "",
    var author: String = "",
    var pages: Int = 0
)

fun main() {
    val book = Book().apply {
        title = "Shum bola"
        author = "G‘afur G‘ulom"
        pages = 160
    }

    println("${book.title} — ${book.author}, ${book.pages} pages")
}