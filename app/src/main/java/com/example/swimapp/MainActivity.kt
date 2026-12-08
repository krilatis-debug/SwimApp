package com.example.swimapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.swimapp.ui.screens.MainAppFlow
import com.example.swimapp.ui.screens.MainViewModel
import com.example.swimapp.ui.screens.OnboardingFlow
import com.example.swimapp.ui.theme.SwimAppTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwimAppTheme {
                SwimAppRoot()
            }
        }
    }
}

@Composable
fun SwimAppRoot(
    viewModel: MainViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        !uiState.isProfileLoaded -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.userProfile == null -> {
            OnboardingFlow(
                uiState = uiState,
                viewModel = viewModel,
                onFinished = {}
            )
        }

        else -> {
            MainAppFlow(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}