package com.example.swimapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SwimExerciseDao {
    @Query("SELECT * FROM swim_exercises ORDER BY id ASC")
    fun getAll(): Flow<List<SwimExerciseEntity>>

    @Query("SELECT * FROM swim_exercises WHERE id = :id")
    fun getById(id: Int): Flow<SwimExerciseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<SwimExerciseEntity>)
}