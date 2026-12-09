package exercise113

import exercise112.Book

fun main() {
    val book = Book("Shum bola", "G‘afur G‘ulom", 160).also {
        println("Created book: ${it.title}")
    }

    println("Pages: ${book.pages}")
}