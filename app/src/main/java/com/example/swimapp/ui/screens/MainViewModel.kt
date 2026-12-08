package com.example.swimapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.swimapp.domain.Difficulty
import com.example.swimapp.domain.Feeling
import com.example.swimapp.domain.PauseDuration
import com.example.swimapp.domain.PlannedWorkout
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimGoal
import com.example.swimapp.domain.SwimGuide
import com.example.swimapp.domain.SwimRepository
import com.example.swimapp.domain.SwimStyle
import com.example.swimapp.domain.UserProfile
import com.example.swimapp.domain.WorkoutLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SwimAppUiState(
    val isProfileLoaded: Boolean = false,
    val userProfile: UserProfile? = null,
    val draftProfile: UserProfile = UserProfile(),
    val exercises: List<SwimExercise> = emptyList(),
    val guides: List<SwimGuide> = emptyList(),
    val weeklyPlan: List<PlannedWorkout> = emptyList(),
    val workoutLogs: List<WorkoutLog> = emptyList(),
    val searchQuery: String = "",
    val selectedStyleFilter: SwimStyle? = null,
    val catalogTabIndex: Int = 0,
    val isSyncing: Boolean = false,
    val isOnline: Boolean = true
)

class MainViewModel(
    private val repository: SwimRepository
) : ViewModel() {

    private val _draftProfile = MutableStateFlow(UserProfile())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedStyle = MutableStateFlow<SwimStyle?>(null)
    private val _catalogTab = MutableStateFlow(0)
    private val _syncState = MutableStateFlow(Pair(false, true))

    val uiState: StateFlow<SwimAppUiState> = combine(
        repository.observeUserProfile(),
        repository.observeExercises(),
        repository.observeGuides(),
        repository.observeWeeklyPlan(),
        repository.observeWorkoutLogs(),
        _draftProfile,
        _searchQuery,
        _selectedStyle,
        _catalogTab,
        _syncState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as UserProfile?
        @Suppress("UNCHECKED_CAST")
        val exercises = values[1] as List<SwimExercise>
        @Suppress("UNCHECKED_CAST")
        val guides = values[2] as List<SwimGuide>
        @Suppress("UNCHECKED_CAST")
        val plan = values[3] as List<PlannedWorkout>
        @Suppress("UNCHECKED_CAST")
        val logs = values[4] as List<WorkoutLog>
        val draft = values[5] as UserProfile
        val query = values[6] as String
        val styleFilter = values[7] as SwimStyle?
        val tab = values[8] as Int
        @Suppress("UNCHECKED_CAST")
        val sync = values[9] as Pair<Boolean, Boolean>

        val filteredExercises = exercises.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.style.title.contains(query, ignoreCase = true)
            val matchesStyle = styleFilter == null || item.style == styleFilter
            matchesQuery && matchesStyle
        }

        val filteredGuides = guides.filter { guide ->
            query.isBlank() ||
                    guide.title.contains(query, ignoreCase = true) ||
                    guide.category.contains(query, ignoreCase = true)
        }

        SwimAppUiState(
            isProfileLoaded = true,
            userProfile = profile,
            draftProfile = draft,
            exercises = filteredExercises,
            guides = filteredGuides,
            weeklyPlan = plan,
            workoutLogs = logs,
            searchQuery = query,
            selectedStyleFilter = styleFilter,
            catalogTabIndex = tab,
            isSyncing = sync.first,
            isOnline = sync.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SwimAppUiState()
    )

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _syncState.update { it.copy(first = true) }
            val result = repository.refresh()
            _syncState.value = Pair(false, result.isSuccess)
        }
    }

    fun updateGoal(goal: SwimGoal) {
        _draftProfile.update { it.copy(goal = goal) }
    }

    fun updateDifficulty(difficulty: Difficulty) {
        _draftProfile.update { it.copy(difficulty = difficulty) }
    }

    fun updatePoolLength(length: Int) {
        _draftProfile.update { it.copy(poolLengthMeters = length) }
    }

    fun toggleEquipment(item: String) {
        _draftProfile.update { current ->
            val updated = if (item in current.equipment) {
                current.equipment - item
            } else {
                current.equipment + item
            }
            current.copy(equipment = updated)
        }
    }

    fun clearEquipment() {
        _draftProfile.update { it.copy(equipment = emptyList()) }
    }

    fun updatePauseDuration(pause: PauseDuration) {
        _draftProfile.update { it.copy(pauseDuration = pause) }
    }

    fun updateSessionsPerWeek(sessions: Int) {
        _draftProfile.update { it.copy(sessionsPerWeek = sessions) }
    }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.saveProfileAndGeneratePlan(_draftProfile.value)
            onDone()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStyleFilterChange(style: SwimStyle?) {
        _selectedStyle.value = style
    }

    fun onCatalogTabChange(index: Int) {
        _catalogTab.value = index
    }

    fun toggleWorkoutCompleted(workout: PlannedWorkout) {
        viewModelScope.launch {
            val newState = !workout.isCompleted
            repository.setWorkoutCompleted(workout.id, newState)
            if (newState) {
                repository.addWorkoutLog(
                    title = workout.title,
                    distanceMeters = workout.targetDistanceMeters,
                    durationMinutes = workout.durationMinutes,
                    style = SwimStyle.FREESTYLE,
                    feeling = Feeling.NORMAL
                )
            }
        }
    }

    fun addExerciseToPlan(exercise: SwimExercise) {
        viewModelScope.launch {
            repository.addExerciseToPlan(exercise)
        }
    }

    fun logCustomWorkout(
        distanceMeters: Int,
        style: SwimStyle,
        feeling: Feeling
    ) {
        viewModelScope.launch {
            val title = when (style) {
                SwimStyle.FREESTYLE -> "Вільне плавання (кроль)"
                SwimStyle.BREASTSTROKE -> "Технічне тренування (брас)"
                SwimStyle.BACKSTROKE -> "Плавання на спині"
                SwimStyle.BREATHING -> "Робота над диханням"
                SwimStyle.BUTTERFLY -> "Тренування батерфляєм"
                SwimStyle.MEDLEY -> "Комплексне плавання"
            }
            val estimatedMinutes = (distanceMeters / 25).coerceAtLeast(10)
            repository.addWorkoutLog(
                title = title,
                distanceMeters = distanceMeters,
                durationMinutes = estimatedMinutes,
                style = style,
                feeling = feeling
            )
        }
    }
}