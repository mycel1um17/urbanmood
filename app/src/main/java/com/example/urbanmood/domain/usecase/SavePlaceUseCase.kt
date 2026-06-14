package com.example.urbanmood.domain.usecase

import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.domain.repository.PlaceRepository
import javax.inject.Inject

class SavePlaceUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(place: Place) {
        repository.savePlace(place.copy(isFavorite = false))
    }
}
