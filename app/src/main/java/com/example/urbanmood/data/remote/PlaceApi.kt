package com.example.urbanmood.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PlaceApi {
    @GET("search")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("addressdetails") addressDetails: Int = 1,
    ): List<PlaceDto>
}
