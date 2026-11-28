package com.example.swimapp.domain

class RefreshExercisesUseCase(
    private val repository: SwimRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.refresh()
    }
}