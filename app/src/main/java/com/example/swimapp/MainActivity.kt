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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.swimapp.ui.theme.SwimAppTheme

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
    val difficulty: Difficulty,
    val description: String
)

sealed class ExerciseUiState {
    data object Empty : ExerciseUiState()
    data class Content(val exercises: List<SwimExercise>) : ExerciseUiState()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwimAppTheme {
                SwimExercisesScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwimExercisesScreen() {
    val context = LocalContext.current

    val sampleExercises = listOf(
        SwimExercise(
            id = 1,
            name = "Розминка вільним стилем",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 200,
            difficulty = Difficulty.BEGINNER,
            description = "Спокійне плавання з акцентом на рівне дихання та довгий гребок."
        ),
        SwimExercise(
            id = 2,
            name = "Робота ніг з дошкою",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 150,
            difficulty = Difficulty.BEGINNER,
            description = "Відпрацювання частого й рівномірного удару ногами від стегна."
        ),
        SwimExercise(
            id = 3,
            name = "Ковзання та гребок брасом",
            style = SwimStyle.BREASTSTROKE,
            distanceMeters = 200,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Контроль фази ковзання після кожного поштовху ногами."
        ),
        SwimExercise(
            id = 4,
            name = "Плавання на спині однією рукою",
            style = SwimStyle.BACKSTROKE,
            distanceMeters = 100,
            difficulty = Difficulty.BEGINNER,
            description = "Вправа на баланс корпусу та правильний пронос руки над водою."
        ),
        SwimExercise(
            id = 5,
            name = "Хвиля дельфіном на грудях",
            style = SwimStyle.BUTTERFLY,
            distanceMeters = 100,
            difficulty = Difficulty.ADVANCED,
            description = "Відпрацювання хвилеподібного руху корпусом без роботи руками."
        ),
        SwimExercise(
            id = 6,
            name = "Інтервальний спринт 4×50 м",
            style = SwimStyle.FREESTYLE,
            distanceMeters = 200,
            difficulty = Difficulty.ADVANCED,
            description = "Швидкі відрізки з відпочинком 20 секунд між серіями."
        ),
        SwimExercise(
            id = 7,
            name = "Зміна стилів 4×50 м",
            style = SwimStyle.MEDLEY,
            distanceMeters = 200,
            difficulty = Difficulty.INTERMEDIATE,
            description = "Послідовне чергування батерфляю, спини, брасу та кролю."
        )
    )

    var searchQuery by remember { mutableStateOf("") }

    val filteredExercises = sampleExercises.filter { exercise ->
        exercise.name.contains(searchQuery, ignoreCase = true) ||
                exercise.style.title.contains(searchQuery, ignoreCase = true)
    }

    val uiState: ExerciseUiState = if (filteredExercises.isEmpty()) {
        ExerciseUiState.Empty
    } else {
        ExerciseUiState.Content(filteredExercises)
    }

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
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Пошук за назвою або стилем") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (uiState) {
                is ExerciseUiState.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Вправ за вашим запитом не знайдено",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                is ExerciseUiState.Content -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.exercises, key = { it.id }) { exercise ->
                            Card(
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
}