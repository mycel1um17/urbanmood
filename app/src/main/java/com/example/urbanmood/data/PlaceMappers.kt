package com.example.urbanmood.data

import com.example.urbanmood.data.local.PlaceEntity
import com.example.urbanmood.data.remote.PlaceDto
import com.example.urbanmood.domain.model.Place

fun PlaceDto.toDomain(): Place {
    val title = displayName.substringBefore(",").ifBlank { "Unknown place" }
    val categoryName = type ?: placeClass ?: "place"
    return Place(
        id = placeId.toString(),
        name = title,
        address = displayName,
        category = categoryName.replaceFirstChar { it.uppercase() },
        latitude = latitude.toDoubleOrNull() ?: 0.0,
        longitude = longitude.toDoubleOrNull() ?: 0.0,
    )
}

fun Place.toEntity(): PlaceEntity = PlaceEntity(
    id = id,
    name = name,
    address = address,
    category = category,
    latitude = latitude,
    longitude = longitude,
    mood = mood,
    note = note,
    isFavorite = isFavorite,
    isVisited = isVisited,
)

fun PlaceEntity.toDomain(): Place = Place(
    id = id,
    name = name,
    address = address,
    category = category,
    latitude = latitude,
    longitude = longitude,
    mood = mood,
    note = note,
    isFavorite = isFavorite,
    isVisited = isVisited,
)
