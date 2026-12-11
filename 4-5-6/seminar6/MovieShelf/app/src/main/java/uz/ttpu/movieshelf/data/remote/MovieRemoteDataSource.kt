package uz.ttpu.movieshelf.data.remote

data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double,
)

// Task 2: all data-source functions are suspend because they do I/O (network, disk,
// database). I/O is slow and must not block the main thread, otherwise the UI freezes.
// suspend lets the caller run them in a coroutine without blocking.
interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}
