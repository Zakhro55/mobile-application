fun notify(message: String, channel: String = "Email"): String {
    return "[$channel] $message"
}

fun main() {
    println(notify("Welcome!"))
    println(notify("Your order is ready.", "SMS"))
    println(notify(channel = "Push", message = "New message."))
}