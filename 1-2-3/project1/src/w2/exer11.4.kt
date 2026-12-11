package exercise114

import exercise112.Book

fun main() {
    Book(title = "Shum bola").let {
        it.pages = 400
        println(it.title)
    }

    Book(title = "Shum bola").apply {
        pages = 400
        println(title)
    }

    Book(title = "Shum bola").also {
        it.pages = 400
        println(it.title)
    }

    // I prefer apply here because I can set the book's properties directly.
}