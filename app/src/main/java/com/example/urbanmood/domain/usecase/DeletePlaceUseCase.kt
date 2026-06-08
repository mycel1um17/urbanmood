package com.example.urbanmood.domain.usecase

import com.example.urbanmood.domain.repository.PlaceRepository
import javax.inject.Inject

class DeletePlaceUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(placeId: String) {
        repository.deletePlace(placeId)
    }
}
