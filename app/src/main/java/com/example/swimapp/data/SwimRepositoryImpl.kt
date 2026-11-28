package com.example.swimapp.data

import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SwimRepositoryImpl(
    private val dao: SwimExerciseDao,
    private val apiService: SwimApiService = RetrofitClient.apiService
) : SwimRepository {

    override fun observeExercises(): Flow<List<SwimExercise>> {
        return dao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeExerciseById(id: Int): Flow<SwimExercise?> {
        return dao.getById(id).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun refresh(): Result<Unit> {
        return try {
            val remoteExercises = apiService.getExercises()
                .take(8)
                .map { dto -> dto.toEntity() }
            dao.insertAll(remoteExercises)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}