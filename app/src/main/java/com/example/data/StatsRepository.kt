package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.PlayerStats

class StatsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadStats(): PlayerStats = PlayerStats(
        bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
        bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
        totalSolved = prefs.getInt(KEY_TOTAL_SOLVED, 0)
    )

    fun recordCorrectAnswer(currentScore: Int, currentStreak: Int): PlayerStats {
        val current = loadStats()
        val updated = PlayerStats(
            bestScore = maxOf(current.bestScore, currentScore),
            bestStreak = maxOf(current.bestStreak, currentStreak),
            totalSolved = current.totalSolved + 1
        )
        prefs.edit()
            .putInt(KEY_BEST_SCORE, updated.bestScore)
            .putInt(KEY_BEST_STREAK, updated.bestStreak)
            .putInt(KEY_TOTAL_SOLVED, updated.totalSolved)
            .apply()
        return updated
    }

    private companion object {
        const val PREFS_NAME = "sigma_x_stats"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_TOTAL_SOLVED = "total_solved"
    }
}
