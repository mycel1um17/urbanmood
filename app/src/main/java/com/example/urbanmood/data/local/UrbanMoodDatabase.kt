package com.example.urbanmood.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.urbanmood.domain.model.Mood

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(MoodConverter::class)
abstract class UrbanMoodDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao
}

class MoodConverter {
    @TypeConverter
    fun toMood(value: String): Mood = Mood.valueOf(value)

    @TypeConverter
    fun fromMood(mood: Mood): String = mood.name
}
