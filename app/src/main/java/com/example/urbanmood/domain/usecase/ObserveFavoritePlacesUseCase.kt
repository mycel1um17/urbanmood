package com.example.urbanmood.domain.usecase

import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavoritePlacesUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    operator fun invoke(): Flow<List<Place>> = repository.observeFavoritePlaces()
}
