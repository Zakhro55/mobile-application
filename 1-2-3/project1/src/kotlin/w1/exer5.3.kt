fun main() {
    val attempts = listOf(1111, 4321, 9999)
    val correctPin = 4321
    var index = 0
    var unlocked = false

    while (index < attempts.size && index < 3 && !unlocked) {
        val pin = attempts[index]
        if (pin == correctPin) {
            unlocked = true
        } else {
            println("Wrong PIN: $pin")
        }
        index++
    }

    println(if (unlocked) "Card unlocked" else "Card locked")

}

// A do-while loop runs at least once.
// If the list is empty, it tries to access attempts[0]
// and crashes with an IndexOutOfBoundsException.
