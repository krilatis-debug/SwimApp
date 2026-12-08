package com.example.swimapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.swimapp.ui.figma.*

@Composable
fun OnboardingFlow(
    uiState: SwimAppUiState,
    viewModel: MainViewModel,
    onFinished: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val draft = uiState.draftProfile

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        when (step) {
            0 -> Greeting_Screen(
                onStartClick = { step = 1 }
            )

            1 -> Choice_1(
                selectedGoal = draft.goal,
                onSelectGoal = { viewModel.updateGoal(it) },
                onNextClick = { step = 2 }
            )

            2 -> Choice_2(
                selectedDifficulty = draft.difficulty,
                onSelectDifficulty = { viewModel.updateDifficulty(it) },
                onBackClick = { step = 1 },
                onNextClick = { step = 3 }
            )

            3 -> Choice_3(
                selectedPoolLength = draft.poolLengthMeters,
                selectedEquipment = draft.equipment,
                onSelectPoolLength = { viewModel.updatePoolLength(it) },
                onToggleEquipment = { viewModel.toggleEquipment(it) },
                onClearEquipment = { viewModel.clearEquipment() },
                onBackClick = { step = 2 },
                onNextClick = { step = 4 }
            )

            4 -> Choice_4(
                selectedPause = draft.pauseDuration,
                sessionsPerWeek = draft.sessionsPerWeek,
                onSelectPause = { viewModel.updatePauseDuration(it) },
                onSessionsChange = { viewModel.updateSessionsPerWeek(it) },
                onBackClick = { step = 3 },
                onNextClick = { step = 5 }
            )

            5 -> Ending(
                profile = draft,
                onBackClick = { step = 4 },
                onFinishClick = {
                    viewModel.completeOnboarding(onFinished)
                }
            )
        }
    }
}