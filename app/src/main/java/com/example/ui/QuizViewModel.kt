package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MathAiRepository
import com.example.data.StatsRepository
import com.example.domain.AnswerEvaluation
import com.example.domain.Difficulty
import com.example.domain.MathQuestion
import com.example.domain.MathTopic
import com.example.domain.PlayerStats
import com.example.domain.QuestionAttempt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_LIVES = 3

sealed interface AppScreen {
    data object Home : AppScreen
    data object Quiz : AppScreen
    data object GameOver : AppScreen
}

sealed interface QuizPhase {
    data object LoadingQuestion : QuizPhase
    data class AwaitingAnswer(val question: MathQuestion) : QuizPhase
    data class EvaluatingAnswer(val question: MathQuestion) : QuizPhase
    data class ShowingFeedback(
        val question: MathQuestion,
        val userAnswer: String,
        val evaluation: AnswerEvaluation,
        val pointsEarned: Int,
        val lifeLost: Boolean
    ) : QuizPhase
    data class Error(val message: String) : QuizPhase
}

data class SigmaXUiState(
    val screen: AppScreen = AppScreen.Home,
    val selectedDifficulty: Difficulty = Difficulty.EXTREME,
    val selectedTopic: MathTopic = MathTopic.MIXED,
    val isUsingPlaceholderAi: Boolean = true,
    val stats: PlayerStats = PlayerStats(),
    val lives: Int = MAX_LIVES,
    val score: Int = 0,
    val streak: Int = 0,
    val sessionBestStreak: Int = 0,
    val questionNumber: Int = 0,
    val answerInput: String = "",
    val inputError: Boolean = false,
    val hintVisible: Boolean = false,
    val quizPhase: QuizPhase = QuizPhase.LoadingQuestion,
    val attempts: List<QuestionAttempt> = emptyList(),
    val askedQuestionIds: Set<String> = emptySet(),
    val lifeLostPulse: Int = 0,
    val showExitDialog: Boolean = false
)

class QuizViewModel(
    private val aiRepository: MathAiRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SigmaXUiState(
            isUsingPlaceholderAi = aiRepository.isUsingPlaceholder,
            stats = statsRepository.loadStats()
        )
    )
    val uiState: StateFlow<SigmaXUiState> = _uiState.asStateFlow()

    fun selectDifficulty(difficulty: Difficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun selectTopic(topic: MathTopic) {
        _uiState.update { it.copy(selectedTopic = topic) }
    }

    fun startNewGame() {
        _uiState.update {
            it.copy(
                screen = AppScreen.Quiz,
                lives = MAX_LIVES,
                score = 0,
                streak = 0,
                sessionBestStreak = 0,
                questionNumber = 0,
                answerInput = "",
                inputError = false,
                hintVisible = false,
                attempts = emptyList(),
                askedQuestionIds = emptySet(),
                showExitDialog = false,
                quizPhase = QuizPhase.LoadingQuestion
            )
        }
        loadNextQuestion()
    }

    fun updateAnswerInput(newText: String) {
        _uiState.update {
            it.copy(
                answerInput = newText,
                inputError = false
            )
        }
    }

    fun insertSymbol(symbol: String) {
        _uiState.update { state ->
            state.copy(
                answerInput = state.answerInput + symbol,
                inputError = false
            )
        }
    }

    fun clearAnswerInput() {
        _uiState.update { it.copy(answerInput = "", inputError = false) }
    }

    fun revealHint() {
        _uiState.update { it.copy(hintVisible = true) }
    }

    fun submitAnswer() {
        val currentState = _uiState.value
        val phase = currentState.quizPhase as? QuizPhase.AwaitingAnswer ?: return
        val rawAnswer = currentState.answerInput.trim()

        if (rawAnswer.isEmpty()) {
            _uiState.update { it.copy(inputError = true) }
            return
        }

        val question = phase.question
        val usedHint = currentState.hintVisible

        _uiState.update { it.copy(quizPhase = QuizPhase.EvaluatingAnswer(question)) }

        viewModelScope.launch {
            try {
                val evaluation = aiRepository.evaluateAnswer(question, rawAnswer)
                _uiState.update { state ->
                    val newLives = if (evaluation.isCorrect) {
                        state.lives
                    } else {
                        (state.lives - 1).coerceAtLeast(0)
                    }
                    val newStreak = if (evaluation.isCorrect) state.streak + 1 else 0
                    val newSessionBestStreak = maxOf(state.sessionBestStreak, newStreak)

                    val hintPenalty = if (usedHint) 0.75 else 1.0
                    val streakBonus = if (evaluation.isCorrect) (newStreak - 1) * 25 else 0
                    val pointsEarned = if (evaluation.isCorrect) {
                        (question.difficulty.basePoints * hintPenalty).toInt() + streakBonus
                    } else {
                        0
                    }

                    val newScore = state.score + pointsEarned
                    val updatedStats = if (evaluation.isCorrect) {
                        statsRepository.recordCorrectAnswer(newScore, newStreak)
                    } else {
                        state.stats
                    }

                    val attempt = QuestionAttempt(
                        question = question,
                        userAnswer = rawAnswer,
                        evaluation = evaluation,
                        pointsEarned = pointsEarned,
                        usedHint = usedHint
                    )

                    state.copy(
                        lives = newLives,
                        score = newScore,
                        streak = newStreak,
                        sessionBestStreak = newSessionBestStreak,
                        stats = updatedStats,
                        attempts = state.attempts + attempt,
                        lifeLostPulse = if (evaluation.isCorrect) {
                            state.lifeLostPulse
                        } else {
                            state.lifeLostPulse + 1
                        },
                        quizPhase = QuizPhase.ShowingFeedback(
                            question = question,
                            userAnswer = rawAnswer,
                            evaluation = evaluation,
                            pointsEarned = pointsEarned,
                            lifeLost = !evaluation.isCorrect
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        quizPhase = QuizPhase.Error(
                            e.localizedMessage ?: "Não foi possível avaliar a resposta."
                        )
                    )
                }
            }
        }
    }

    fun proceedAfterFeedback() {
        val currentState = _uiState.value
        if (currentState.lives <= 0) {
            _uiState.update { it.copy(screen = AppScreen.GameOver) }
        } else {
            loadNextQuestion()
        }
    }

    fun retryLoadQuestion() {
        loadNextQuestion()
    }

    fun requestExitQuiz() {
        _uiState.update { it.copy(showExitDialog = true) }
    }

    fun dismissExitDialog() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun confirmExitToHome() {
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                showExitDialog = false,
                answerInput = "",
                inputError = false,
                hintVisible = false
            )
        }
    }

    fun returnToHome() {
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                showExitDialog = false
            )
        }
    }

    private fun loadNextQuestion() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                answerInput = "",
                inputError = false,
                hintVisible = false,
                quizPhase = QuizPhase.LoadingQuestion
            )
        }

        viewModelScope.launch {
            try {
                val question = aiRepository.generateQuestion(
                    difficulty = current.selectedDifficulty,
                    topic = current.selectedTopic,
                    askedQuestionIds = current.askedQuestionIds
                )
                _uiState.update { state ->
                    state.copy(
                        questionNumber = state.questionNumber + 1,
                        askedQuestionIds = state.askedQuestionIds + question.id,
                        quizPhase = QuizPhase.AwaitingAnswer(question)
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        quizPhase = QuizPhase.Error(
                            e.localizedMessage ?: "Não foi possível carregar a questão."
                        )
                    )
                }
            }
        }
    }

    class Factory(
        private val aiRepository: MathAiRepository,
        private val statsRepository: StatsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuizViewModel(aiRepository, statsRepository) as T
        }
    }
}
