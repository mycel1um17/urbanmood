package com.example.urbanmood.data

import com.example.urbanmood.data.local.PlaceDao
import com.example.urbanmood.data.remote.PlaceApi
import com.example.urbanmood.domain.model.Mood
import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.domain.repository.PlaceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class PlaceRepositoryImpl @Inject constructor(
    private val placeApi: PlaceApi,
    private val placeDao: PlaceDao,
) : PlaceRepository {
    override suspend fun searchPlaces(query: String): Result<List<Place>> {
        return withContext(Dispatchers.IO) {
            runCatching {
                buildSearchQueries(query)
                    .flatMap { searchQuery ->
                        placeApi.searchPlaces(searchQuery).map { it.toDomain() }
                    }
                    .distinctBy { it.id }
                    .sortedWith(compareBy<Place> { it.name }.thenBy { it.address })
            }
        }
    }

    override fun observeSavedPlaces(): Flow<List<Place>> {
        return placeDao.observePlaces().map { places -> places.map { it.toDomain() } }
    }

    override fun observeFavoritePlaces(): Flow<List<Place>> {
        return placeDao.observeFavorites().map { places -> places.map { it.toDomain() } }
    }

    override suspend fun savePlace(place: Place) {
        placeDao.upsertPlace(place.toEntity())
    }

    override suspend fun deletePlace(placeId: String) {
        placeDao.deletePlace(placeId)
    }

    override suspend fun updateMood(placeId: String, mood: Mood) {
        placeDao.updateMood(placeId, mood)
    }

    override suspend fun markVisited(placeId: String, visited: Boolean) {
        placeDao.markVisited(placeId, visited)
    }

    override suspend fun setFavorite(placeId: String, favorite: Boolean) {
        placeDao.setFavorite(placeId, favorite)
    }

    private fun buildSearchQueries(query: String): List<String> {
        val preparedQuery = query.trim()
        if (!preparedQuery.containsParkRequest()) {
            return listOf(preparedQuery)
        }

        val city = preparedQuery
            .replace(Regex("\\bparks?\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\bпарк[аиов]?\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { preparedQuery }

        return listOf(
            "park in $city",
            "parks $city",
            "парк $city",
            "сквер $city",
            "сад $city",
            preparedQuery,
        ).distinct()
    }

    private fun String.containsParkRequest(): Boolean {
        return contains("park", ignoreCase = true) || contains("парк", ignoreCase = true)
    }
}
