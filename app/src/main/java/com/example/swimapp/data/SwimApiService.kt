package com.example.swimapp.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface SwimApiService {
    @GET("posts")
    suspend fun getExercises(): List<SwimExerciseDto>

    @GET("posts/{id}")
    suspend fun getExerciseById(@Path("id") id: Int): SwimExerciseDto
}

object RetrofitClient {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val apiService: SwimApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SwimApiService::class.java)
    }
}