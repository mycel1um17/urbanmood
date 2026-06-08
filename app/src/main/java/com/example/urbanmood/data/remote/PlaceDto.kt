package com.example.urbanmood.data.remote

import com.google.gson.annotations.SerializedName

data class PlaceDto(
    @SerializedName("place_id")
    val placeId: Long,
    @SerializedName("display_name")
    val displayName: String,
    @SerializedName("lat")
    val latitude: String,
    @SerializedName("lon")
    val longitude: String,
    @SerializedName("class")
    val placeClass: String?,
    @SerializedName("type")
    val type: String?,
)
