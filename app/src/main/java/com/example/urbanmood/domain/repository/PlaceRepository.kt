package com.example.urbanmood.domain.repository

import com.example.urbanmood.domain.model.Mood
import com.example.urbanmood.domain.model.Place
import kotlinx.coroutines.flow.Flow

interface PlaceRepository {
    suspend fun searchPlaces(query: String): Result<List<Place>>

    fun observeSavedPlaces(): Flow<List<Place>>

    fun observeFavoritePlaces(): Flow<List<Place>>

    suspend fun savePlace(place: Place)

    suspend fun deletePlace(placeId: String)

    suspend fun updateMood(placeId: String, mood: Mood)

    suspend fun markVisited(placeId: String, visited: Boolean)

    suspend fun setFavorite(placeId: String, favorite: Boolean)
}
