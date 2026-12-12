package uz.ttpu.movieshelf.data.mapper

import uz.ttpu.movieshelf.data.remote.MovieDto
import uz.ttpu.movieshelf.domain.model.Movie

// Task 3: the mapper lives in the data layer because only the data layer knows MovieDto.
// The domain must not know about DTOs (the server format); if the mapper were in the
// domain, the domain would import a data class and depend on an outer layer.
fun MovieDto.toDomain(isFavorite: Boolean): Movie = Movie(
    id = id,
    title = title,
    year = releaseYear,
    rating = score,
    isFavorite = isFavorite,
)
