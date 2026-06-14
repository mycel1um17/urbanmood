package com.example.urbanmood.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.urbanmood.domain.model.Place
import com.example.urbanmood.domain.usecase.DeletePlaceUseCase
import com.example.urbanmood.domain.usecase.MarkPlaceVisitedUseCase
import com.example.urbanmood.domain.usecase.ObserveFavoritePlacesUseCase
import com.example.urbanmood.domain.usecase.ObserveSavedPlacesUseCase
import com.example.urbanmood.domain.usecase.SavePlaceUseCase
import com.example.urbanmood.domain.usecase.SearchPlacesUseCase
import com.example.urbanmood.domain.usecase.SetPlaceFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UrbanMoodViewModel @Inject constructor(
    private val searchPlacesUseCase: SearchPlacesUseCase,
    private val observeSavedPlacesUseCase: ObserveSavedPlacesUseCase,
    private val observeFavoritePlacesUseCase: ObserveFavoritePlacesUseCase,
    private val savePlaceUseCase: SavePlaceUseCase,
    private val deletePlaceUseCase: DeletePlaceUseCase,
    private val markPlaceVisitedUseCase: MarkPlaceVisitedUseCase,
    private val setPlaceFavoriteUseCase: SetPlaceFavoriteUseCase,
) : ViewModel() {
    private val _uiState = MutableLiveData(UrbanMoodUiState())
    val uiState: LiveData<UrbanMoodUiState> = _uiState

    init {
        observeLocalPlaces()
    }

    fun updateQuery(query: String) {
        updateState { it.copy(query = query) }
    }

    fun search() {
        val query = _uiState.value?.query.orEmpty()
        updateState { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            searchPlacesUseCase(query)
                .onSuccess { places ->
                    updateState {
                        it.copy(
                            searchResults = places,
                            selectedPlace = places.firstOrNull() ?: it.selectedPlace,
                            isLoading = false,
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Could not load places",
                        )
                    }
                }
        }
    }

    fun selectPlace(place: Place) {
        updateState { it.copy(selectedPlace = place) }
    }

    fun saveSelectedPlace() {
        val place = _uiState.value?.selectedPlace ?: return
        viewModelScope.launch {
            savePlaceUseCase(place)
        }
    }

    fun deletePlace(place: Place) {
        viewModelScope.launch {
            deletePlaceUseCase(place.id)
        }
    }

    fun setVisited(place: Place, visited: Boolean) {
        viewModelScope.launch {
            markPlaceVisitedUseCase(place.id, visited)
        }
    }

    fun setFavorite(place: Place, favorite: Boolean) {
        viewModelScope.launch {
            setPlaceFavoriteUseCase(place.id, favorite)
        }
    }

    private fun observeLocalPlaces() {
        viewModelScope.launch {
            observeSavedPlacesUseCase().collectLatest { places ->
                updateState { state ->
                    state.copy(savedPlaces = places)
                }
            }
        }
        viewModelScope.launch {
            observeFavoritePlacesUseCase().collectLatest { places ->
                updateState { state ->
                    state.copy(favoritePlaces = places)
                }
            }
        }
    }

    private fun updateState(reducer: (UrbanMoodUiState) -> UrbanMoodUiState) {
        _uiState.value = reducer(_uiState.value ?: UrbanMoodUiState())
    }
}
