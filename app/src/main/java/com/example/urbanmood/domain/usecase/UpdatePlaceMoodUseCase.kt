package com.example.urbanmood.domain.usecase

import com.example.urbanmood.domain.model.Mood
import com.example.urbanmood.domain.repository.PlaceRepository
import javax.inject.Inject

class UpdatePlaceMoodUseCase @Inject constructor(
    private val repository: PlaceRepository,
) {
    suspend operator fun invoke(placeId: String, mood: Mood) {
        repository.updateMood(placeId, mood)
    }
}
