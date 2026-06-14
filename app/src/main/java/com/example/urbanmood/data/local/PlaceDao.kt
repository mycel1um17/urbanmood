package com.example.urbanmood.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.urbanmood.domain.model.Mood
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY name COLLATE NOCASE")
    fun observePlaces(): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE isFavorite = 1 ORDER BY name COLLATE NOCASE")
    fun observeFavorites(): Flow<List<PlaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlace(place: PlaceEntity)

    @Query("DELETE FROM places WHERE id = :placeId")
    suspend fun deletePlace(placeId: String)

    @Query("UPDATE places SET mood = :mood WHERE id = :placeId")
    suspend fun updateMood(placeId: String, mood: Mood)

    @Query("UPDATE places SET isVisited = :visited WHERE id = :placeId")
    suspend fun markVisited(placeId: String, visited: Boolean)

    @Query("UPDATE places SET isFavorite = :favorite WHERE id = :placeId")
    suspend fun setFavorite(placeId: String, favorite: Boolean)
}
