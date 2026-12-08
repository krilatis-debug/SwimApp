package com.example.swimapp.data

import com.example.swimapp.domain.Feeling
import com.example.swimapp.domain.GeneratePersonalPlanUseCase
import com.example.swimapp.domain.PlannedWorkout
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimGuide
import com.example.swimapp.domain.SwimRepository
import com.example.swimapp.domain.SwimStyle
import com.example.swimapp.domain.UserProfile
import com.example.swimapp.domain.WorkoutLog
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SwimRepositoryImpl(
    private val dao: SwimExerciseDao,
    private val trackerDao: SwimTrackerDao,
    private val firebaseDatabase: FirebaseDatabase,
    private val planGenerator: GeneratePersonalPlanUseCase
) : SwimRepository {

    override fun observeExercises(): Flow<List<SwimExercise>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override fun observeExerciseById(id: Int): Flow<SwimExercise?> =
        dao.getById(id).map { it?.toDomain() }

    override suspend fun refresh(): Result<Unit> {
        return try {
            val exercisesSnap = firebaseDatabase.getReference("exercises").get().awaitSnapshot()
            val remoteExercises = exercisesSnap.children.mapNotNull {
                it.getValue(SwimExerciseDto::class.java)?.toEntity()
            }
            if (remoteExercises.isNotEmpty()) {
                dao.insertAll(remoteExercises)
            }

            val guidesSnap = firebaseDatabase.getReference("guides").get().awaitSnapshot()
            val remoteGuides = guidesSnap.children.mapNotNull {
                it.getValue(SwimGuideDto::class.java)?.toEntity()
            }
            if (remoteGuides.isNotEmpty()) {
                trackerDao.insertGuides(remoteGuides)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeGuides(): Flow<List<SwimGuide>> =
        trackerDao.observeGuides().map { list -> list.map { it.toDomain() } }

    override fun observeUserProfile(): Flow<UserProfile?> =
        trackerDao.observeProfile().map { it?.toDomain() }

    override suspend fun saveProfileAndGeneratePlan(profile: UserProfile): Result<Unit> {
        return try {
            trackerDao.saveProfile(profile.toEntity())
            var exercises = dao.getAll().first().map { it.toDomain() }
            if (exercises.isEmpty()) {
                refresh()
                exercises = dao.getAll().first().map { it.toDomain() }
            }
            val generated = planGenerator(profile, exercises)
            trackerDao.clearWeeklyPlan()
            trackerDao.insertWeeklyPlan(
                generated.map {
                    PlannedWorkoutEntity(
                        orderNumber = it.orderNumber,
                        exerciseId = it.exerciseId,
                        title = it.title,
                        targetDistanceMeters = it.targetDistanceMeters,
                        durationMinutes = it.durationMinutes,
                        isCompleted = it.isCompleted
                    )
                }
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeWeeklyPlan(): Flow<List<PlannedWorkout>> =
        trackerDao.observeWeeklyPlan().map { list -> list.map { it.toDomain() } }

    override suspend fun setWorkoutCompleted(workoutId: Int, completed: Boolean) {
        trackerDao.updateWorkoutCompleted(workoutId, completed)
    }

    override suspend fun addExerciseToPlan(exercise: SwimExercise) {
        val current = trackerDao.observeWeeklyPlan().first()
        val nextOrder = (current.maxOfOrNull { it.orderNumber } ?: 0) + 1
        trackerDao.insertWeeklyPlan(
            listOf(
                PlannedWorkoutEntity(
                    orderNumber = nextOrder,
                    exerciseId = exercise.id,
                    title = exercise.name,
                    targetDistanceMeters = exercise.distanceMeters,
                    durationMinutes = exercise.durationMinutes,
                    isCompleted = false
                )
            )
        )
    }

    override fun observeWorkoutLogs(): Flow<List<WorkoutLog>> =
        trackerDao.observeWorkoutLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun addWorkoutLog(
        title: String,
        distanceMeters: Int,
        durationMinutes: Int,
        style: SwimStyle,
        feeling: Feeling
    ) {
        val formatter = SimpleDateFormat("dd MMM", Locale("uk", "UA"))
        trackerDao.insertWorkoutLog(
            WorkoutLogEntity(
                title = title,
                distanceMeters = distanceMeters,
                durationMinutes = durationMinutes,
                styleName = style.name,
                feelingName = feeling.name,
                dateLabel = formatter.format(Date())
            )
        )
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