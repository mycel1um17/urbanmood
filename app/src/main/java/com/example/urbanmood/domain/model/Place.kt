package com.example.urbanmood.domain.model

data class Place(
    val id: String,
    val name: String,
    val address: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val mood: Mood = Mood.Calm,
    val note: String = "",
    val isFavorite: Boolean = false,
    val isVisited: Boolean = false,
)

enum class Mood(val label: String) {
    Calm("Calm"),
    Inspired("Inspired"),
    Social("Social"),
    Focused("Focused"),
}
