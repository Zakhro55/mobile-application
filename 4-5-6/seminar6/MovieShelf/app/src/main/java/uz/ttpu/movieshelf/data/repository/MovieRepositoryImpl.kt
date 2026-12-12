package uz.ttpu.movieshelf.data.repository

import uz.ttpu.movieshelf.data.local.MovieLocalDataSource
import uz.ttpu.movieshelf.data.mapper.toDomain
import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.data.remote.MovieRemoteDataSource
import uz.ttpu.movieshelf.domain.model.MoviesResult
import uz.ttpu.movieshelf.domain.repository.MovieRepository
import java.io.IOException

class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
) : MovieRepository {

    override suspend fun getMovies(): MoviesResult {
        // Local storage is the source of truth for favorites.
        val favoriteIds = local.getFavoriteIds()
        return try {
            // Fresh remote data wins: save it to the cache and return it.
            val fresh = remote.fetchMovies()
            local.saveMovies(fresh)
            MoviesResult(fresh.toDomain(favoriteIds), isFromCache = false)
        } catch (e: IOException) {
            // Only IOException is caught; CancellationException is not an IOException,
            // so coroutine cancellation still works.
            val cached = local.getCachedMovies() ?: throw e
            MoviesResult(cached.toDomain(favoriteIds), isFromCache = true)
        }
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val isFavoriteNow = movieId !in local.getFavoriteIds()
        local.setFavorite(movieId, isFavoriteNow)
        return isFavoriteNow
    }

    private fun List<MovieDto>.toDomain(favoriteIds: Set<Int>) =
        map { it.toDomain(isFavorite = it.id in favoriteIds) }
}
