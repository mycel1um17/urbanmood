package com.example.urbanmood.presentation

import com.example.urbanmood.domain.model.Place

data class UrbanMoodUiState(
    val query: String = "Krasnoyarsk park",
    val searchResults: List<Place> = emptyList(),
    val savedPlaces: List<Place> = emptyList(),
    val favoritePlaces: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
