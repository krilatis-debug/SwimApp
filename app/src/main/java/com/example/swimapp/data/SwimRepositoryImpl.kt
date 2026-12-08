package com.example.swimapp.data

import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimRepository
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SwimRepositoryImpl(
    private val dao: SwimExerciseDao,
    private val firebaseDatabase: FirebaseDatabase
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
            val snapshot = firebaseDatabase.getReference("exercises")
                .get()
                .awaitSnapshot()

            val remoteExercises = snapshot.children.mapNotNull { child ->
                child.getValue(SwimExerciseDto::class.java)?.toEntity()
            }

            if (remoteExercises.isNotEmpty()) {
                dao.insertAll(remoteExercises)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun Task<DataSnapshot>.awaitSnapshot(): DataSnapshot =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                if (continuation.isActive) continuation.resume(result)
            }
            addOnFailureListener { exception ->
                if (continuation.isActive) continuation.resumeWithException(exception)
            }
        }
}