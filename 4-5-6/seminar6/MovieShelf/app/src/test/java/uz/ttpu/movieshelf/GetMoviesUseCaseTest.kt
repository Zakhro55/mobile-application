package uz.ttpu.movieshelf

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.ttpu.movieshelf.domain.model.Movie
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import uz.ttpu.movieshelf.domain.usecase.GetFavoriteMoviesUseCase
import uz.ttpu.movieshelf.domain.usecase.GetMoviesUseCase

class FakeMovieRepository(
    private val result: MoviesResult,
) : MovieRepository {
    override suspend fun getMovies() = result
    override suspend fun toggleFavorite(movieId: Int) = true
}

class GetMoviesUseCaseTest {

    @Test
    fun movies_are_sorted_by_rating_desc_then_title() = runBlocking<Unit> {
        // Arrange: B (8.0), A (8.0), C (9.1)
        val repository = FakeMovieRepository(
            MoviesResult(
                movies = listOf(
                    Movie(1, "B", 2020, 8.0),
                    Movie(2, "A", 2021, 8.0),
                    Movie(3, "C", 2022, 9.1),
                ),
                isFromCache = false,
            )
        )

        // Act
        val result = GetMoviesUseCase(repository)()

        // Assert
        assertEquals(listOf("C", "A", "B"), result.movies.map { it.title })
    }

    @Test
    fun is_from_cache_flag_is_passed_through() = runBlocking<Unit> {
        val repository = FakeMovieRepository(
            MoviesResult(movies = listOf(Movie(1, "A", 2020, 8.0)), isFromCache = true)
        )

        val result = GetMoviesUseCase(repository)()

        assertTrue(result.isFromCache)
    }

    @Test
    fun favorites_use_case_keeps_only_favorites_in_sorted_order() = runBlocking<Unit> {
        val repository = FakeMovieRepository(
            MoviesResult(
                movies = listOf(
                    Movie(1, "B", 2020, 8.0, isFavorite = true),
                    Movie(2, "A", 2021, 8.0),
                    Movie(3, "C", 2022, 9.1, isFavorite = true),
                ),
                isFromCache = true,
            )
        )

        val result = GetFavoriteMoviesUseCase(GetMoviesUseCase(repository))()

        assertEquals(listOf("C", "B"), result.movies.map { it.title })
        assertTrue(result.isFromCache)
    }
}
