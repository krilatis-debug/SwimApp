package com.example.swimapp.domain

class GetExercisesUseCase(
    private val repository: SwimRepository
) {
    suspend operator fun invoke(): List<SwimExercise> {
        return repository.getExercises()
    }
}