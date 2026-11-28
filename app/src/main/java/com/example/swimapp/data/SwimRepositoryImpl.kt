package com.example.swimapp.data

import com.example.swimapp.domain.Difficulty
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimRepository
import com.example.swimapp.domain.SwimStyle

class SwimRepositoryImpl : SwimRepository {

    private val exercises = listOf(
        SwimExercise(
            id = 1,
            name = "Розминка вільним стилем",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 200,
            durationMinutes = 6,
            difficulty = Difficulty.BEGINNER,
            equipment = "Окуляри, шапочка",
            description = "Спокійне плавання з акцентом на рівне дихання та довгий гребок.",
            techniqueTips = "Виконуйте вдих на кожен третій гребок, не піднімайте голову високо над водою та повністю витягуйте руку вперед перед початком захвату."
        ),
        SwimExercise(
            id = 2,
            name = "Робота ніг з дошкою",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 150,
            durationMinutes = 5,
            difficulty = Difficulty.BEGINNER,
            equipment = "Дошка для плавання",
            description = "Відпрацювання частого й рівномірного удару ногами від стегна.",
            techniqueTips = "Тримайте руки на передньому краї дошки, коліна майже прямі, носки відтягнуті. Рух починається від стегна, а не від коліна."
        ),
        SwimExercise(
            id = 3,
            name = "Ковзання та гребок брасом",
            style = SwimStyle.BREASTSTROKE,
            distanceMeters = 200,
            durationMinutes = 7,
            difficulty = Difficulty.INTERMEDIATE,
            equipment = "Окуляри, шапочка",
            description = "Контроль фази ковзання після кожного поштовху ногами.",
            techniqueTips = "Після поштовху ногами витягніть руки вперед і витримайте паузу 1–2 секунди, щоб максимально використати інерцію ковзання."
        ),
        SwimExercise(
            id = 4,
            name = "Плавання на спині однією рукою",
            style = SwimStyle.BACKSTROKE,
            distanceMeters = 100,
            durationMinutes = 4,
            difficulty = Difficulty.BEGINNER,
            equipment = "Окуляри, шапочка",
            description = "Вправа на баланс корпусу та правильний пронос руки над водою.",
            techniqueTips = "Одна рука витягнута вздовж тіла, інша виконує повний цикл гребка. Погляд спрямований вертикально вгору, підборіддя не притискати до грудей."
        ),
        SwimExercise(
            id = 5,
            name = "Хвиля дельфіном на грудях",
            style = SwimStyle.BUTTERFLY,
            distanceMeters = 100,
            durationMinutes = 5,
            difficulty = Difficulty.ADVANCED,
            equipment = "Ласти (за бажанням)",
            description = "Відпрацювання хвилеподібного руху корпусом без роботи руками.",
            techniqueTips = "Рух починається від грудної клітки та переходить у таз і стопи. Виконуйте два удари ногами на один цикл дихання."
        ),
        SwimExercise(
            id = 6,
            name = "Інтервальний спринт 4×50 м",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 200,
            durationMinutes = 8,
            difficulty = Difficulty.ADVANCED,
            equipment = "Окуляри, секундомір",
            description = "Швидкі відрізки з відпочинком 20 секунд між серіями.",
            techniqueTips = "Підтримуйте високий темп гребків на перших 25 метрах і контролюйте потужне відштовхування від бортика після повороту."
        ),
        SwimExercise(
            id = 7,
            name = "Зміна стилів 4×50 м",
            style = SwimStyle.MEDLEY,
            distanceMeters = 200,
            durationMinutes = 8,
            difficulty = Difficulty.INTERMEDIATE,
            equipment = "Окуляри, шапочка",
            description = "Послідовне чергування батерфляю, спини, брасу та кролю.",
            techniqueTips = "Слідкуйте за плавним переходом між стилями на поворотах і зберігайте рівномірний розподіл сил на всю дистанцію."
        )
    )

    override suspend fun getExercises(): List<SwimExercise> {
        return exercises
    }

    override suspend fun getExerciseById(id: Int): SwimExercise? {
        return exercises.find { it.id == id }
    }
}