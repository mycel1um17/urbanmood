package com.example.urbanmood.domain.usecase

import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.domain.repository.PlaceRepository
import javax.inject.Inject

class SearchPlacesUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(query: String): Result<List<Place>> {
        val preparedQuery = query.trim()
        if (preparedQuery.length < 2) {
            return Result.success(emptyList())
        }
        return repository.searchPlaces(preparedQuery)
    }
}
