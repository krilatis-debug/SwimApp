package com.example.swimapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.swimapp.ui.theme.SwimAppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SwimStyle(val title: String) {
    FREESTYLE("Кроль"),
    BREASTSTROKE("Брас"),
    BACKSTROKE("На спині"),
    BUTTERFLY("Батерфляй"),
    MEDLEY("Комплекс")
}

enum class Difficulty(val title: String) {
    BEGINNER("Початковий"),
    INTERMEDIATE("Середній"),
    ADVANCED("Просунутий")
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

data class ExercisesUiState(
    val exercises: List<SwimExercise> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false
)

class SwimExercisesViewModel : ViewModel() {

    private val allExercises = listOf(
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

    private val _uiState = MutableStateFlow(
        ExercisesUiState(
            exercises = allExercises,
            searchQuery = "",
            isLoading = false
        )
    )
    val uiState: StateFlow<ExercisesUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(newQuery: String) {
        val filtered = if (newQuery.isBlank()) {
            allExercises
        } else {
            allExercises.filter { exercise ->
                exercise.name.contains(newQuery, ignoreCase = true) ||
                        exercise.style.title.contains(newQuery, ignoreCase = true)
            }
        }
        _uiState.update { currentState ->
            currentState.copy(
                exercises = filtered,
                searchQuery = newQuery
            )
        }
    }

    fun getExerciseById(id: Int?): SwimExercise? {
        return allExercises.find { it.id == id }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwimAppTheme {
                SwimAppNavigation()
            }
        }
    }
}

@Composable
fun SwimAppNavigation(
    exercisesViewModel: SwimExercisesViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        composable("list") {
            SwimExercisesScreen(
                onExerciseClick = { id ->
                    navController.navigate("details/$id")
                },
                viewModel = exercisesViewModel
            )
        }

        composable(
            route = "details/{itemId}",
            arguments = listOf(
                navArgument("itemId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId")
            val selectedExercise = exercisesViewModel.getExerciseById(itemId)

            ExerciseDetailScreen(
                exercise = selectedExercise,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwimExercisesScreen(
    onExerciseClick: (Int) -> Unit,
    viewModel: SwimExercisesViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("SwimApp — Вправи") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                label = { Text("Пошук за назвою або стилем") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.exercises.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Вправ за вашим запитом не знайдено",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.exercises, key = { it.id }) { exercise ->
                        Card(
                            onClick = { onExerciseClick(exercise.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = exercise.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = exercise.style.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = exercise.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${exercise.distanceMeters} м • ${exercise.difficulty.title}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Button(
                                        onClick = {
                                            Toast.makeText(
                                                context,
                                                "Додано в план: ${exercise.name}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    ) {
                                        Text("У план")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: SwimExercise?,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Деталі вправи") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (exercise == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Вправу не знайдено")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Стиль: ${exercise.style.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Дистанція:", fontWeight = FontWeight.SemiBold)
                            Text("${exercise.distanceMeters} м")
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Орієнтовний час:", fontWeight = FontWeight.SemiBold)
                            Text("${exercise.durationMinutes} хв")
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Складність:", fontWeight = FontWeight.SemiBold)
                            Text(exercise.difficulty.title)
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Інвентар:", fontWeight = FontWeight.SemiBold)
                            Text(exercise.equipment)
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Опис вправи",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = exercise.description,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Техніка виконання",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = exercise.techniqueTips,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        Toast.makeText(
                            context,
                            "Вправу «${exercise.name}» додано до тренування",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Додати в тренування")
                }

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Повернутися до списку")
                }
            }
        }
    }
}