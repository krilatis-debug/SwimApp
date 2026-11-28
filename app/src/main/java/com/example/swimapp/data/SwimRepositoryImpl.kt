package com.example.swimapp.data

import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimRepository

class SwimRepositoryImpl(
    private val apiService: SwimApiService = RetrofitClient.apiService
) : SwimRepository {

    override suspend fun getExercises(): List<SwimExercise> {
        return try {
            apiService.getExercises()
                .take(8)
                .map { dto -> dto.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getExerciseById(id: Int): SwimExercise? {
        return try {
            apiService.getExerciseById(id).toDomain()
        } catch (e: Exception) {
            null
        }
    }
}