package com.example.swimapp.domain

class GetExerciseByIdUseCase(
    private val repository: SwimRepository
) {
    suspend operator fun invoke(id: Int): SwimExercise? {
        return repository.getExerciseById(id)
    }
}