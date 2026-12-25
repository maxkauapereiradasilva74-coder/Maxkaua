package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PlaceholderMathAiRepository
import com.example.data.StatsRepository
import com.example.ui.AppScreen
import com.example.ui.QuizViewModel
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.SigmaXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val aiRepository = PlaceholderMathAiRepository()
        val statsRepository = StatsRepository(applicationContext)

        setContent {
            SigmaXTheme {
                val viewModel: QuizViewModel = viewModel(
                    factory = QuizViewModel.Factory(
                        aiRepository = aiRepository,
                        statsRepository = statsRepository
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = uiState.screen,
                    animationSpec = tween(durationMillis = 280),
                    label = "screen_crossfade"
                ) { screen ->
                    when (screen) {
                        is AppScreen.Home -> HomeScreen(
                            uiState = uiState,
                            onSelectDifficulty = viewModel::selectDifficulty,
                            onSelectTopic = viewModel::selectTopic,
                            onStartChallenge = viewModel::startNewGame
                        )

                        is AppScreen.Quiz -> QuizScreen(
                            uiState = uiState,
                            onAnswerChange = viewModel::updateAnswerInput,
                            onInsertSymbol = viewModel::insertSymbol,
                            onClearAnswer = viewModel::clearAnswerInput,
                            onSubmitAnswer = viewModel::submitAnswer,
                            onRevealHint = viewModel::revealHint,
                            onProceedAfterFeedback = viewModel::proceedAfterFeedback,
                            onRetryLoad = viewModel::retryLoadQuestion,
                            onRequestExit = viewModel::requestExitQuiz,
                            onDismissExitDialog = viewModel::dismissExitDialog,
                            onConfirmExit = viewModel::confirmExitToHome
                        )

                        is AppScreen.GameOver -> GameOverScreen(
                            uiState = uiState,
                            onPlayAgain = viewModel::startNewGame,
                            onBackHome = viewModel::returnToHome
                        )
                    }
                }
            }
        }
    }
}
