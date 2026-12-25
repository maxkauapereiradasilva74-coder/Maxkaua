package com.example.data

import com.example.domain.MathQuestion
import kotlin.math.abs

/**
 * Normalizes free-text math expressions and compares user input against
 * canonical answers, aliases, equivalent fractions, and decimal approximations.
 */
object MathAnswerMatcher {

    fun normalize(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace("\u2212", "-") // unicode minus
            .replace("\u2013", "-") // en-dash
            .replace("\u2014", "-") // em-dash
            .replace("×", "*")
            .replace("·", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace("⁴", "^4")
            .replace("√", "sqrt")
            .replace(",", ".")
            .replace(Regex("\\s+"), "")
            .replace("^( ", "^(")
            .replace(Regex("^\\+"), "")
    }

    fun matches(question: MathQuestion, rawInput: String): Boolean {
        val cleaned = normalize(rawInput)
        if (cleaned.isEmpty()) return false

        val candidates = (listOf(question.canonicalAnswer) + question.acceptedAliases)
            .map { normalize(it) }
            .toSet()

        if (cleaned in candidates) return true

        // Strip outer matching parentheses if present e.g. (1/2) -> 1/2
        val unwrapped = stripOuterParentheses(cleaned)
        if (unwrapped in candidates) return true

        // Allow omitting * before pi/sqrt/e in simple forms like 2sqrt(3) vs 2*sqrt(3)
        val noMulCleaned = unwrapped.replace("*", "")
        if (candidates.any { it.replace("*", "") == noMulCleaned }) return true

        // Handle "sqrtpi" vs "sqrt(pi)"
        val normalizedSqrt = normalizeSqrtCalls(unwrapped)
        if (candidates.any { normalizeSqrtCalls(it) == normalizedSqrt }) return true

        // Numeric / fraction equivalence check
        val targetNumeric = question.numericValue ?: parseSimpleNumberOrFraction(
            normalize(question.canonicalAnswer)
        )
        val userNumeric = parseSimpleNumberOrFraction(unwrapped)
        if (targetNumeric != null && userNumeric != null) {
            if (abs(targetNumeric - userNumeric) <= 1e-3) {
                return true
            }
        }

        return false
    }

    private fun stripOuterParentheses(value: String): String {
        var result = value
        while (result.startsWith("(") && result.endsWith(")") && result.length > 2) {
            var depth = 0
            var enclosesAll = true
            for (i in result.indices) {
                when (result[i]) {
                    '(' -> depth++
                    ')' -> depth--
                }
                if (depth == 0 && i < result.lastIndex) {
                    enclosesAll = false
                    break
                }
            }
            if (enclosesAll && depth == 0) {
                result = result.substring(1, result.lastIndex)
            } else {
                break
            }
        }
        return result
    }

    private fun normalizeSqrtCalls(value: String): String {
        // Converts "sqrtpi" -> "sqrt(pi)", "sqrt2" -> "sqrt(2)"
        return value.replace(Regex("sqrt([a-z0-9]+)(?!\\()")) { match ->
            "sqrt(${match.groupValues[1]})"
        }
    }

    private fun parseSimpleNumberOrFraction(expr: String): Double? {
        expr.toDoubleOrNull()?.let { return it }

        // Handle simple fraction like -3/2 or 1/4
        val fractionRegex = Regex("^(-?\\d+(?:\\.\\d+)?)/(-?\\d+(?:\\.\\d+)?)$")
        fractionRegex.matchEntire(expr)?.let { match ->
            val num = match.groupValues[1].toDoubleOrNull() ?: return null
            val den = match.groupValues[2].toDoubleOrNull() ?: return null
            if (den == 0.0) return null
            return num / den
        }

        return null
    }
}
