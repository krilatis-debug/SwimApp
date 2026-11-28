package com.example.swimapp

import android.content.Context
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.swimapp.data.AppDatabase
import com.example.swimapp.data.SwimRepositoryImpl
import com.example.swimapp.domain.GetExerciseByIdUseCase
import com.example.swimapp.domain.GetExercisesUseCase
import com.example.swimapp.domain.RefreshExercisesUseCase
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimRepository
import com.example.swimapp.ui.theme.SwimAppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExercisesUiState(
    val exercises: List<SwimExercise> = emptyList(),
    val selectedExercise: SwimExercise? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val syncErrorMessage: String? = null
)

class SwimExercisesViewModel(
    private val getExercisesUseCase: GetExercisesUseCase,
    private val getExerciseByIdUseCase: GetExerciseByIdUseCase,
    private val refreshExercisesUseCase: RefreshExercisesUseCase
) : ViewModel() {

    private var cachedExercises: List<SwimExercise> = emptyList()
    private var detailJob: Job? = null

    private val _uiState = MutableStateFlow(ExercisesUiState(isLoading = true))
    val uiState: StateFlow<ExercisesUiState> = _uiState.asStateFlow()

    init {
        observeLocalExercises()
        refreshExercises()
    }

    private fun observeLocalExercises() {
        viewModelScope.launch {
            getExercisesUseCase().collect { localList ->
                cachedExercises = localList
                _uiState.update { currentState ->
                    currentState.copy(
                        exercises = filterExercises(localList, currentState.searchQuery),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun refreshExercises() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = cachedExercises.isEmpty(), syncErrorMessage = null) }
            val result = refreshExercisesUseCase()
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    syncErrorMessage = if (result.isFailure) {
                        "Немає з'єднання. Показано збережені дані"
                    } else {
                        null
                    }
                )
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { currentState ->
            currentState.copy(
                exercises = filterExercises(cachedExercises, newQuery),
                searchQuery = newQuery
            )
        }
    }

    fun selectExerciseById(id: Int?) {
        detailJob?.cancel()
        if (id == null) {
            _uiState.update { it.copy(selectedExercise = null) }
            return
        }
        detailJob = viewModelScope.launch {
            getExerciseByIdUseCase(id).collect { exercise ->
                _uiState.update { it.copy(selectedExercise = exercise) }
            }
        }
    }

    private fun filterExercises(list: List<SwimExercise>, query: String): List<SwimExercise> {
        if (query.isBlank()) return list
        return list.filter { exercise ->
            exercise.name.contains(query, ignoreCase = true) ||
                    exercise.style.title.contains(query, ignoreCase = true)
        }
    }
}

class SwimViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = AppDatabase.getInstance(appContext)
        val repository: SwimRepository = SwimRepositoryImpl(database.swimExerciseDao())
        return SwimExercisesViewModel(
            getExercisesUseCase = GetExercisesUseCase(repository),
            getExerciseByIdUseCase = GetExerciseByIdUseCase(repository),
            refreshExercisesUseCase = RefreshExercisesUseCase(repository)
        ) as T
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
fun SwimAppNavigation() {
    val context = LocalContext.current
    val exercisesViewModel: SwimExercisesViewModel = viewModel(
        factory = SwimViewModelFactory(context)
    )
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
            val uiState by exercisesViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(itemId) {
                exercisesViewModel.selectExerciseById(itemId)
            }

            ExerciseDetailScreen(
                exercise = uiState.selectedExercise,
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
    viewModel: SwimExercisesViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("SwimApp — Вправи (Offline-first)") }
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

            if (uiState.syncErrorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.syncErrorMessage ?: "",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.refreshExercises() }) {
                            Text("Оновити")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.exercises.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.exercises.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Немає збережених вправ",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { viewModel.refreshExercises() }) {
                                Text("Завантажити")
                            }
                        }
                    }
                }

                else -> {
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
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2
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