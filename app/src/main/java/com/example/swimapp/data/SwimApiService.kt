package com.example.swimapp.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SwimApiService {
    @GET("posts")
    suspend fun getExercises(): List<SwimExerciseDto>

    @GET("posts/{id}")
    suspend fun getExerciseById(@Path("id") id: Int): SwimExerciseDto

    @GET("posts")
    suspend fun getExercisesByGroup(@Query("userId") userId: Int): List<SwimExerciseDto>
}