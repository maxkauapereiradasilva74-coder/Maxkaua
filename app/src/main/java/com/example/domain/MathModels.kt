package com.example.domain

enum class Difficulty(
    val displayName: String,
    val basePoints: Int,
    val rank: Int
) {
    EASY("Fácil", 50, 0),
    HARD("Difícil", 100, 1),
    EXTREME("Extrema", 200, 2),
    IMPOSSIBLE("Impossível", 350, 3)
}

enum class MathTopic(val displayName: String) {
    MIXED("Misto"),
    CALCULUS("Cálculo"),
    NUMBER_THEORY("Teoria dos Números"),
    COMBINATORICS("Combinatória"),
    GEOMETRY("Geometria"),
    ALGEBRA("Álgebra")
}

data class MathQuestion(
    val id: String,
    val topic: MathTopic,
    val difficulty: Difficulty,
    val prompt: String,
    val expression: String?,
    val canonicalAnswer: String,
    val acceptedAliases: List<String>,
    val numericValue: Double? = null,
    val hint: String,
    val explanation: String,
    val isPlaceholder: Boolean = true
)

data class AnswerEvaluation(
    val isCorrect: Boolean,
    val normalizedUserAnswer: String,
    val feedbackMessage: String,
    val expectedAnswer: String,
    val explanation: String,
    val isPlaceholder: Boolean = true
)

data class QuestionAttempt(
    val question: MathQuestion,
    val userAnswer: String,
    val evaluation: AnswerEvaluation,
    val pointsEarned: Int,
    val usedHint: Boolean
)

data class PlayerStats(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val totalSolved: Int = 0
)
