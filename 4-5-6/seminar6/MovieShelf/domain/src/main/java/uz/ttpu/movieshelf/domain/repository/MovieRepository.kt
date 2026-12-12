package uz.ttpu.movieshelf.domain.repository

import uz.ttpu.movieshelf.domain.model.MoviesResult

// Task 6: the interface (C) is owned by the domain. The use cases (A) depend on it and
// MovieRepositoryImpl (B) in the data layer implements it, so the arrow now points inward.
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}
