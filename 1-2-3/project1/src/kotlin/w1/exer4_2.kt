fun main() {
    val defaultPlaylist = listOf("Believer", "Halo", "Yellow", "Hello", "Perfect")

    // defaultPlaylist.add("Counting Stars")
    // Error: unresolved reference 'add'.

    val likedSongs = mutableListOf<String>()
    likedSongs.add("Halo")
    likedSongs.add("Yellow")
    likedSongs.add("Perfect")

    println("Default playlist: $defaultPlaylist")
    println("Liked songs: $likedSongs")
}