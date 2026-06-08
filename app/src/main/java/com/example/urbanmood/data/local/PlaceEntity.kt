package com.example.urbanmood.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.urbanmood.domain.model.Mood

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val address: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val mood: Mood,
    val note: String,
    val isFavorite: Boolean,
    val isVisited: Boolean,
)
