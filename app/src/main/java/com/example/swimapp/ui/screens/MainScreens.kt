package com.example.swimapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.swimapp.domain.Feeling
import com.example.swimapp.domain.PlannedWorkout
import com.example.swimapp.domain.SwimExercise
import com.example.swimapp.domain.SwimGuide
import com.example.swimapp.domain.SwimStyle
import com.example.swimapp.ui.theme.*

@Composable
fun MainAppFlow(
    uiState: SwimAppUiState,
    viewModel: MainViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var openedExerciseId by remember { mutableStateOf<Int?>(null) }
    var openedGuideId by remember { mutableStateOf<Int?>(null) }
    var showLogModal by remember { mutableStateOf(false) }

    val openedExercise = uiState.exercises.find { it.id == openedExerciseId }
    val openedGuide = uiState.guides.find { it.id == openedGuideId }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            openedExercise != null -> {
                com.example.swimapp.ui.figma.Exercise_Details(
                    exercise = openedExercise,
                    poolLengthMeters = uiState.userProfile?.poolLengthMeters ?: 25,
                    onBackClick = { openedExerciseId = null },
                    onCompleteExercise = { exercise ->
                        val matchingWorkout = uiState.weeklyPlan.firstOrNull {
                            it.exerciseId == exercise.id && !it.isCompleted
                        }
                        if (matchingWorkout != null) {
                            viewModel.toggleWorkoutCompleted(matchingWorkout)
                        } else {
                            viewModel.logCustomWorkout(
                                distanceMeters = exercise.distanceMeters,
                                style = exercise.style,
                                feeling = com.example.swimapp.domain.Feeling.NORMAL
                            )
                        }
                        openedExerciseId = null
                        selectedTab = 2
                    }
                )
            }

            openedGuide != null -> {
                GuideDetailsScreen(
                    guide = openedGuide,
                    onBackClick = { openedGuideId = null }
                )
            }

            selectedTab == 0 -> {
                com.example.swimapp.ui.figma.My_Plan(
                    uiState = uiState,
                    onToggleWorkout = { viewModel.toggleWorkoutCompleted(it) },
                    onOpenExercise = { openedExerciseId = it },
                    onRefresh = { viewModel.refreshData() },
                    onNavigateTab = { selectedTab = it }
                )
            }

            selectedTab == 1 -> {
                if (uiState.catalogTabIndex == 0) {
                    com.example.swimapp.ui.figma.Catalog_Exercises(
                        exercises = uiState.exercises,
                        searchQuery = uiState.searchQuery,
                        selectedStyle = uiState.selectedStyleFilter,
                        onSearchChange = { viewModel.onSearchQueryChange(it) },
                        onStyleChange = { viewModel.onStyleFilterChange(it) },
                        onSwitchToGuides = { viewModel.onCatalogTabChange(1) },
                        onOpenExercise = { openedExerciseId = it },
                        onNavigateTab = { selectedTab = it }
                    )
                } else {
                    com.example.swimapp.ui.figma.Catalog_Guides(
                        guides = uiState.guides,
                        searchQuery = uiState.searchQuery,
                        selectedStyle = uiState.selectedStyleFilter,
                        onSearchChange = { viewModel.onSearchQueryChange(it) },
                        onStyleChange = { viewModel.onStyleFilterChange(it) },
                        onSwitchToExercises = { viewModel.onCatalogTabChange(0) },
                        onOpenGuide = { openedGuideId = it },
                        onNavigateTab = { selectedTab = it }
                    )
                }
            }

            else -> {
                com.example.swimapp.ui.figma.Tracker(
                    uiState = uiState,
                    onOpenLogModal = { showLogModal = true },
                    onNavigateTab = { selectedTab = it }
                )
            }
        }

        if (showLogModal) {
            com.example.swimapp.ui.figma.Log_Workout_Modal(
                onDismiss = { showLogModal = false },
                onSaveWorkout = { distance, style, feeling ->
                    viewModel.logCustomWorkout(
                        distanceMeters = distance,
                        style = style,
                        feeling = feeling
                    )
                    showLogModal = false
                }
            )
        }
    }
}

@Composable
private fun MyPlanScreen(
    uiState: SwimAppUiState,
    onToggleWorkout: (PlannedWorkout) -> Unit,
    onOpenExercise: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    val plan = uiState.weeklyPlan
    val completedCount = plan.count { it.isCompleted }
    val progress = if (plan.isNotEmpty()) completedCount.toFloat() / plan.size else 0f
    val poolLength = uiState.userProfile?.poolLengthMeters ?: 25
    val difficultyTitle = uiState.userProfile?.difficulty?.title ?: "Початковий"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Мій план",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwimTextPrimary
                )
                Surface(
                    modifier = Modifier.clickable { onRefresh() },
                    shape = RoundedCornerShape(20.dp),
                    color = if (uiState.isOnline) SwimSuccessContainer else SwimIceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (uiState.isOnline) SwimSuccessGreen else SwimBluePrimary)
                        )
                        Text(
                            text = if (uiState.isOnline) "Firebase Online" else "Офлайн кеш",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (uiState.isOnline) SwimSuccessGreen else SwimBluePrimary
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SwimIceContainer,
                border = BorderStroke(1.5.dp, SwimBluePrimary)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Тиждень 1. Відновлення дихання",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwimTextPrimary
                    )
                    Text(
                        text = "$completedCount з ${plan.size} тренувань виконано",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SwimBluePrimary
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SwimBluePrimary,
                        trackColor = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagChip(text = "Басейн $poolLength м")
                        TagChip(text = "$difficultyTitle рівень")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Програма на тиждень",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SwimTextPrimary
            )
        }

        items(plan, key = { it.id }) { workout ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenExercise(workout.exerciseId) },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, SwimOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "0${workout.orderNumber} • ${workout.title}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SwimTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${workout.targetDistanceMeters} м • ${workout.durationMinutes} хв",
                            fontSize = 13.sp,
                            color = SwimTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (workout.isCompleted) {
                        Surface(
                            modifier = Modifier.clickable { onToggleWorkout(workout) },
                            shape = RoundedCornerShape(20.dp),
                            color = SwimSuccessContainer
                        ) {
                            Text(
                                text = "Виконано",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SwimSuccessGreen
                            )
                        }
                    } else {
                        Button(
                            onClick = { onToggleWorkout(workout) },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SwimBluePrimary)
                        ) {
                            Text("Позначити", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogScreen(
    uiState: SwimAppUiState,
    onTabChange: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onStyleChange: (SwimStyle?) -> Unit,
    onOpenExercise: (Int) -> Unit,
    onOpenGuide: (Int) -> Unit
) {
    val styleFilters = listOf(
        null to "Усі",
        SwimStyle.BREATHING to "Дихання",
        SwimStyle.FREESTYLE to "Кроль",
        SwimStyle.BREASTSTROKE to "Брас",
        SwimStyle.BACKSTROKE to "На спині"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Text(
            text = "Каталог гайдів та вправ",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = SwimTextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SwimIceContainer,
            border = BorderStroke(1.dp, SwimOutline)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Вправи", "Навчальні гайди").forEachIndexed { index, title ->
                    val selected = uiState.catalogTabIndex == index
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTabChange(index) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) SwimBluePrimary else Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else SwimTextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Пошук вправи або стилю...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.catalogTabIndex == 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                styleFilters.forEach { (style, label) ->
                    FilterChip(
                        selected = uiState.selectedStyleFilter == style,
                        onClick = { onStyleChange(style) },
                        label = { Text(label) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.catalogTabIndex == 0) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(uiState.exercises, key = { it.id }) { exercise ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenExercise(exercise.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SwimOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "0${exercise.id}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SwimBluePrimary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exercise.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SwimTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = exercise.description,
                                    fontSize = 13.sp,
                                    color = SwimTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = exercise.style.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SwimBluePrimary
                                    )
                                    Text(
                                        text = "${exercise.distanceMeters} м",
                                        fontSize = 12.sp,
                                        color = SwimTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(uiState.guides, key = { it.id }) { guide ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGuide(guide.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SwimOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TagChip(text = guide.category)
                                Text(
                                    text = "${guide.readTimeMinutes} хв",
                                    fontSize = 12.sp,
                                    color = SwimTextSecondary
                                )
                            }
                            Text(
                                text = guide.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SwimTextPrimary
                            )
                            Text(
                                text = guide.levelTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SwimBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerScreen(
    uiState: SwimAppUiState,
    onOpenLogModal: () -> Unit
) {
    val logs = uiState.workoutLogs
    val plan = uiState.weeklyPlan
    val totalDistance = logs.sumOf { it.distanceMeters }
    val completionPercent = if (plan.isNotEmpty()) {
        (plan.count { it.isCompleted } * 100) / plan.size
    } else 0
    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд")
    val activeDaysCount = logs.size.coerceIn(1, 7)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Трекер тренувань",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwimTextPrimary
                )
                Button(
                    onClick = onOpenLogModal,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SwimBluePrimary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Запис", fontSize = 13.sp)
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SwimIceContainer,
                border = BorderStroke(1.dp, SwimOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Активність цього тижня",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwimTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        days.forEachIndexed { index, day ->
                            val active = index < activeDaysCount
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (active) SwimBluePrimary else Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else SwimTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBox(
                    value = "$totalDistance м",
                    label = "Дистанція",
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    value = "${logs.size}",
                    label = "Тренувань",
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    value = "$completionPercent%",
                    label = "Виконано",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Історія занять",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SwimTextPrimary
            )
        }

        if (logs.isEmpty()) {
            item {
                Text(
                    text = "Поки немає записаних тренувань. Натисніть «+ Запис» або позначте вправу у плані.",
                    fontSize = 14.sp,
                    color = SwimTextSecondary
                )
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SwimOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.dateLabel,
                                fontSize = 11.sp,
                                color = SwimTextSecondary
                            )
                            Text(
                                text = log.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SwimTextPrimary
                            )
                            Text(
                                text = "${log.distanceMeters} м • ${log.durationMinutes} хв • ${log.style.title}",
                                fontSize = 12.sp,
                                color = SwimTextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SwimIceContainer
                        ) {
                            Text(
                                text = log.feeling.title,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SwimBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseDetailsScreen(
    exercise: SwimExercise,
    poolLength: Int,
    onBackClick: () -> Unit,
    onAddToPlanClick: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        containerColor = SwimBackground,
        topBar = {
            TopAppBar(
                title = { Text("Деталі вправи", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Назад", color = SwimBluePrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = exercise.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SwimTextPrimary
            )
            Text(
                text = "${exercise.style.title} • ${exercise.difficulty.title}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = SwimBluePrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Дистанція", "${exercise.distanceMeters} м", Modifier.weight(1f), invert = true)
                StatBox("Час", "${exercise.durationMinutes} хв", Modifier.weight(1f), invert = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("Інвентар", exercise.equipment, Modifier.weight(1f), invert = true)
                StatBox("Басейн", "$poolLength м", Modifier.weight(1f), invert = true)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SwimIceSurface,
                border = BorderStroke(1.dp, SwimOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Техніка виконання",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwimTextPrimary
                    )
                    Text(
                        text = exercise.techniqueTips,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = SwimTextSecondary
                    )
                }
            }

            Button(
                onClick = {
                    onAddToPlanClick()
                    Toast.makeText(context, "Додано у «Мій план»", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SwimBluePrimary)
            ) {
                Text("Додати у мій план", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuideDetailsScreen(
    guide: SwimGuide,
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = SwimBackground,
        topBar = {
            TopAppBar(
                title = { Text("Навчальний гайд", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("← Назад", color = SwimBluePrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TagChip(text = guide.category)
                TagChip(text = "${guide.readTimeMinutes} хв читання")
            }
            Text(
                text = guide.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SwimTextPrimary
            )
            Text(
                text = guide.summary,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = SwimTextSecondary
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SwimIceContainer,
                border = BorderStroke(1.dp, SwimOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ключові поради",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SwimTextPrimary
                    )
                    guide.keyPoints.forEachIndexed { idx, point ->
                        Text(
                            text = "0${idx + 1}. $point",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = SwimTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogWorkoutBottomSheet(
    onDismiss: () -> Unit,
    onSave: (Int, SwimStyle, Feeling) -> Unit
) {
    var selectedDistance by remember { mutableIntStateOf(500) }
    var selectedStyle by remember { mutableStateOf(SwimStyle.FREESTYLE) }
    var selectedFeeling by remember { mutableStateOf(Feeling.NORMAL) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Записати тренування",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwimTextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = null)
                }
            }

            Text("Дистанція", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SwimTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(400, 500, 750, 1000).forEach { dist ->
                    FilterChip(
                        selected = selectedDistance == dist,
                        onClick = { selectedDistance = dist },
                        label = { Text("$dist м") }
                    )
                }
            }

            Text("Стиль плавання", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SwimTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    SwimStyle.FREESTYLE,
                    SwimStyle.BREASTSTROKE,
                    SwimStyle.BACKSTROKE,
                    SwimStyle.MEDLEY
                ).forEach { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style.title) }
                    )
                }
            }

            Text("Самопочуття", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SwimTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Feeling.entries.forEach { feeling ->
                    FilterChip(
                        selected = selectedFeeling == feeling,
                        onClick = { selectedFeeling = feeling },
                        label = { Text(feeling.title) }
                    )
                }
            }

            Button(
                onClick = { onSave(selectedDistance, selectedStyle, selectedFeeling) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SwimBluePrimary)
            ) {
                Text("Зберегти в трекер", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TagChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SwimOutline)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = SwimTextPrimary
        )
    }
}

@Composable
private fun StatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    invert: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SwimIceSurface,
        border = BorderStroke(1.dp, SwimOutline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (invert) value else label,
                fontSize = 12.sp,
                color = SwimTextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (invert) label else value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SwimBluePrimary
            )
        }
    }
}