package com.example.swimapp.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.swimapp.domain.Difficulty
import com.example.swimapp.domain.Feeling
import com.example.swimapp.domain.PauseDuration
import com.example.swimapp.domain.PlannedWorkout
import com.example.swimapp.domain.SwimGoal
import com.example.swimapp.domain.SwimGuide
import com.example.swimapp.domain.SwimStyle
import com.example.swimapp.domain.UserProfile
import com.example.swimapp.domain.WorkoutLog
import kotlinx.coroutines.flow.Flow

data class SwimGuideDto(
    val id: Int = 0,
    val title: String = "",
    val category: String = "",
    val levelTitle: String = "",
    val readTimeMinutes: Int = 4,
    val summary: String = "",
    val keyPoints: List<String> = emptyList()
)

@Entity(tableName = "guides")
data class SwimGuideEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val category: String,
    val levelTitle: String,
    val readTimeMinutes: Int,
    val summary: String,
    val keyPointsJoined: String
)

fun SwimGuideDto.toEntity() = SwimGuideEntity(
    id = id,
    title = title,
    category = category,
    levelTitle = levelTitle,
    readTimeMinutes = readTimeMinutes,
    summary = summary,
    keyPointsJoined = keyPoints.joinToString("\n")
)

fun SwimGuideEntity.toDomain() = SwimGuide(
    id = id,
    title = title,
    category = category,
    levelTitle = levelTitle,
    readTimeMinutes = readTimeMinutes,
    summary = summary,
    keyPoints = keyPointsJoined.split("\n").filter { it.isNotBlank() }
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val goalName: String,
    val difficultyName: String,
    val poolLengthMeters: Int,
    val equipmentJoined: String,
    val pauseDurationName: String,
    val sessionsPerWeek: Int
)

fun UserProfile.toEntity() = UserProfileEntity(
    id = 1,
    goalName = goal.name,
    difficultyName = difficulty.name,
    poolLengthMeters = poolLengthMeters,
    equipmentJoined = equipment.joinToString(", "),
    pauseDurationName = pauseDuration.name,
    sessionsPerWeek = sessionsPerWeek
)

fun UserProfileEntity.toDomain() = UserProfile(
    goal = SwimGoal.entries.find { it.name == goalName } ?: SwimGoal.RESTORE_SKILLS,
    difficulty = Difficulty.entries.find { it.name == difficultyName } ?: Difficulty.BEGINNER,
    poolLengthMeters = poolLengthMeters,
    equipment = equipmentJoined.split(", ").filter { it.isNotBlank() },
    pauseDuration = PauseDuration.entries.find { it.name == pauseDurationName }
        ?: PauseDuration.ONE_TO_SIX_MONTHS,
    sessionsPerWeek = sessionsPerWeek
)

@Entity(tableName = "planned_workouts")
data class PlannedWorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: Int,
    val exerciseId: Int,
    val title: String,
    val targetDistanceMeters: Int,
    val durationMinutes: Int,
    val isCompleted: Boolean
)

fun PlannedWorkoutEntity.toDomain() = PlannedWorkout(
    id = id,
    orderNumber = orderNumber,
    exerciseId = exerciseId,
    title = title,
    targetDistanceMeters = targetDistanceMeters,
    durationMinutes = durationMinutes,
    isCompleted = isCompleted
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val styleName: String,
    val feelingName: String,
    val dateLabel: String
)

fun WorkoutLogEntity.toDomain() = WorkoutLog(
    id = id,
    title = title,
    distanceMeters = distanceMeters,
    durationMinutes = durationMinutes,
    style = SwimStyle.entries.find { it.name == styleName } ?: SwimStyle.FREESTYLE,
    feeling = Feeling.entries.find { it.name == feelingName } ?: Feeling.NORMAL,
    dateLabel = dateLabel
)

@Dao
interface SwimTrackerDao {
    @Query("SELECT * FROM guides ORDER BY id ASC")
    fun observeGuides(): Flow<List<SwimGuideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuides(guides: List<SwimGuideEntity>)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM planned_workouts ORDER BY orderNumber ASC")
    fun observeWeeklyPlan(): Flow<List<PlannedWorkoutEntity>>

    @Query("DELETE FROM planned_workouts")
    suspend fun clearWeeklyPlan()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyPlan(items: List<PlannedWorkoutEntity>)

    @Query("UPDATE planned_workouts SET isCompleted = :completed WHERE id = :workoutId")
    suspend fun updateWorkoutCompleted(workoutId: Int, completed: Boolean)

    @Query("SELECT * FROM workout_logs ORDER BY id DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)
}