fun main() {
    var nickname: String? = null
    println(nickname?.length ?: 0)

    nickname = "Zahro"
    println(nickname?.length ?: 0)
}