package com.example

import com.example.data.MathAnswerMatcher
import com.example.data.PlaceholderMathAiRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAnswerMatcherTest {

    @Test
    fun allSampleQuestionsMatchCanonicalAndAliases() {
        val questions = PlaceholderMathAiRepository.sampleQuestionBank
        assertTrue("Expected at least 25 hard questions", questions.size >= 25)
        for (q in questions) {
            assertTrue(
                "Canonical answer failed for ${q.id}: ${q.canonicalAnswer}",
                MathAnswerMatcher.matches(q, q.canonicalAnswer)
            )
            for (alias in q.acceptedAliases) {
                assertTrue(
                    "Alias failed for ${q.id}: $alias",
                    MathAnswerMatcher.matches(q, alias)
                )
            }
        }
    }

    @Test
    fun matchesFlexibleFormatsAndRejectsWrongAnswers() {
        val basel = PlaceholderMathAiRepository.sampleQuestionBank.first { it.id == "calc_3" }
        assertTrue(MathAnswerMatcher.matches(basel, "π² / 6"))
        assertTrue(MathAnswerMatcher.matches(basel, " (pi^2/6) "))
        assertFalse(MathAnswerMatcher.matches(basel, "pi^2/8"))

        val limit = PlaceholderMathAiRepository.sampleQuestionBank.first { it.id == "calc_1" }
        assertTrue(MathAnswerMatcher.matches(limit, "0,5"))
        assertTrue(MathAnswerMatcher.matches(limit, "2/4"))
        assertFalse(MathAnswerMatcher.matches(limit, "1"))

        val gaussian = PlaceholderMathAiRepository.sampleQuestionBank.first { it.id == "calc_5" }
        assertTrue(MathAnswerMatcher.matches(gaussian, "√π"))
        assertTrue(MathAnswerMatcher.matches(gaussian, "sqrt pi"))
        assertFalse(MathAnswerMatcher.matches(gaussian, "pi"))

        val euler = PlaceholderMathAiRepository.sampleQuestionBank.first { it.id == "alg_3" }
        assertTrue(MathAnswerMatcher.matches(euler, "e^(−π/2)"))
        assertFalse(MathAnswerMatcher.matches(euler, "e^(pi/2)"))
    }
}
