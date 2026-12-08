package com.example.swimapp.domain

enum class SwimStyle(val title: String) {
    FREESTYLE("Кроль"),
    BREASTSTROKE("Брас"),
    BACKSTROKE("На спині"),
    BREATHING("Дихання"),
    BUTTERFLY("Батерфляй"),
    MEDLEY("Комплекс")
}

enum class Difficulty(val title: String) {
    BEGINNER("Початковий"),
    INTERMEDIATE("Середній"),
    ADVANCED("Просунутий")
}

enum class SwimGoal(val code: String, val title: String) {
    RESTORE_SKILLS("01", "Відновити навички"),
    BREATHING("02", "Поставити дихання"),
    TECHNIQUE("03", "Покращити техніку"),
    ENDURANCE("04", "Розвинути витривалість"),
    WEIGHT_LOSS("05", "Схуднення та тонус"),
    STRESS_RELIEF("06", "Зняття стресу")
}

enum class PauseDuration(val title: String, val distanceMultiplier: Double) {
    LESS_THAN_MONTH("Менше місяця", 1.0),
    ONE_TO_SIX_MONTHS("1–6 місяців", 0.85),
    OVER_HALF_YEAR("Більше півроку", 0.7),
    YEARS("Роками не плавав", 0.6)
}

enum class Feeling(val title: String) {
    EASY("Легко"),
    NORMAL("Нормально"),
    HARD("Важко")
}

data class SwimExercise(
    val id: Int,
    val name: String,
    val style: SwimStyle,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val difficulty: Difficulty,
    val equipment: String,
    val description: String,
    val techniqueTips: String
)

data class SwimGuide(
    val id: Int,
    val title: String,
    val category: String,
    val levelTitle: String,
    val readTimeMinutes: Int,
    val summary: String,
    val keyPoints: List<String>
)

data class UserProfile(
    val goal: SwimGoal = SwimGoal.RESTORE_SKILLS,
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val poolLengthMeters: Int = 25,
    val equipment: List<String> = emptyList(),
    val pauseDuration: PauseDuration = PauseDuration.ONE_TO_SIX_MONTHS,
    val sessionsPerWeek: Int = 3
)

data class PlannedWorkout(
    val id: Int,
    val orderNumber: Int,
    val exerciseId: Int,
    val title: String,
    val targetDistanceMeters: Int,
    val durationMinutes: Int,
    val isCompleted: Boolean
)

data class WorkoutLog(
    val id: Int = 0,
    val title: String,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val style: SwimStyle,
    val feeling: Feeling,
    val dateLabel: String
)