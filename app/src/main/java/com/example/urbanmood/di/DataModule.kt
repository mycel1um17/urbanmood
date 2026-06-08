package com.example.urbanmood.di

import android.content.Context
import androidx.room.Room
import com.example.urbanmood.data.PlaceRepositoryImpl
import com.example.urbanmood.data.local.PlaceDao
import com.example.urbanmood.data.local.UrbanMoodDatabase
import com.example.urbanmood.data.remote.PlaceApi
import com.example.urbanmood.domain.repository.PlaceRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPlaceRepository(repository: PlaceRepositoryImpl): PlaceRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "UrbanMood coursework app")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun providePlaceApi(retrofit: Retrofit): PlaceApi = retrofit.create(PlaceApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): UrbanMoodDatabase {
        return Room.databaseBuilder(
            context,
            UrbanMoodDatabase::class.java,
            "urban_mood.db",
        ).build()
    }

    @Provides
    fun providePlaceDao(database: UrbanMoodDatabase): PlaceDao = database.placeDao()
}
