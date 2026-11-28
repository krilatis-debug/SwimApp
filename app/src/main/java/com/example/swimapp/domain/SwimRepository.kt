package com.example.swimapp.domain

interface SwimRepository {
    suspend fun getExercises(): List<SwimExercise>
    suspend fun getExerciseById(id: Int): SwimExercise?
}