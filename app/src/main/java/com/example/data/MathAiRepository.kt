package com.example.data

import com.example.domain.AnswerEvaluation
import com.example.domain.Difficulty
import com.example.domain.MathQuestion
import com.example.domain.MathTopic
import kotlinx.coroutines.delay

/**
 * Single AI boundary for generating hard math questions and grading text answers.
 *
 * When Firebase AI Logic is enabled, replace [PlaceholderMathAiRepository] with a
 * Firebase AI Logic (Gemini) implementation behind this same interface.
 */
interface MathAiRepository {
    val isUsingPlaceholder: Boolean

    suspend fun generateQuestion(
        difficulty: Difficulty,
        topic: MathTopic,
        askedQuestionIds: Set<String>
    ): MathQuestion

    suspend fun evaluateAnswer(
        question: MathQuestion,
        userAnswer: String
    ): AnswerEvaluation
}

/**
 * Clearly labeled placeholder/demo implementation used when Firebase setup is declined.
 * Provides a verified bank of difficult olympiad & university-level mathematics questions
 * in Portuguese and local expression-aware grading.
 */
class PlaceholderMathAiRepository : MathAiRepository {

    override val isUsingPlaceholder: Boolean = true

    override suspend fun generateQuestion(
        difficulty: Difficulty,
        topic: MathTopic,
        askedQuestionIds: Set<String>
    ): MathQuestion {
        // Brief pause to keep the loading state legible and responsive.
        delay(350L)

        val byTopic = if (topic == MathTopic.MIXED) {
            sampleQuestionBank
        } else {
            sampleQuestionBank.filter { it.topic == topic }
        }

        val unaskedInTier = byTopic.filter {
            it.difficulty == difficulty && it.id !in askedQuestionIds
        }
        val unaskedEasyGlobal = if (difficulty == Difficulty.EASY) {
            sampleQuestionBank.filter { it.difficulty == Difficulty.EASY && it.id !in askedQuestionIds }
        } else {
            emptyList()
        }
        val allEasyGlobal = if (difficulty == Difficulty.EASY) {
            sampleQuestionBank.filter { it.difficulty == Difficulty.EASY }
        } else {
            emptyList()
        }
        val unaskedAnyTier = byTopic.filter { it.id !in askedQuestionIds }
        val unaskedGlobal = sampleQuestionBank.filter { it.id !in askedQuestionIds }

        val pool = when {
            difficulty == Difficulty.EASY && unaskedInTier.isNotEmpty() -> unaskedInTier
            difficulty == Difficulty.EASY && unaskedEasyGlobal.isNotEmpty() -> unaskedEasyGlobal
            difficulty == Difficulty.EASY && allEasyGlobal.isNotEmpty() -> allEasyGlobal
            unaskedInTier.isNotEmpty() -> unaskedInTier
            unaskedAnyTier.isNotEmpty() -> unaskedAnyTier
            unaskedGlobal.isNotEmpty() -> unaskedGlobal
            else -> byTopic.ifEmpty { sampleQuestionBank }
        }

        return pool.random()
    }

    override suspend fun evaluateAnswer(
        question: MathQuestion,
        userAnswer: String
    ): AnswerEvaluation {
        delay(220L)
        val isCorrect = MathAnswerMatcher.matches(question, userAnswer)
        val normalized = MathAnswerMatcher.normalize(userAnswer)
        val feedback = if (isCorrect) {
            "Excelente raciocínio! Sua resposta equivale exatamente ao resultado esperado. (Correção de exemplo local)"
        } else {
            "Não corresponde ao resultado correto. Você perdeu 1 vida — revise a resolução abaixo. (Correção de exemplo local)"
        }
        return AnswerEvaluation(
            isCorrect = isCorrect,
            normalizedUserAnswer = normalized,
            feedbackMessage = feedback,
            expectedAnswer = question.canonicalAnswer,
            explanation = question.explanation,
            isPlaceholder = true
        )
    }

    companion object {
        val sampleQuestionBank: List<MathQuestion> = listOf(
            // ==================== FÁCIL (CONTAS BÁSICAS) ====================
            MathQuestion(
                id = "easy_1",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 2 + 2?",
                expression = "2 + 2",
                canonicalAnswer = "4",
                acceptedAliases = listOf("4.0", "quatro"),
                numericValue = 4.0,
                hint = "Some dois mais dois.",
                explanation = "2 + 2 = 4."
            ),
            MathQuestion(
                id = "easy_2",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 10 × 30?",
                expression = "10 × 30",
                canonicalAnswer = "300",
                acceptedAliases = listOf("300.0"),
                numericValue = 300.0,
                hint = "Multiplique 1 × 3 e acrescente os dois zeros.",
                explanation = "10 × 30 = 300."
            ),
            MathQuestion(
                id = "easy_3",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 40 + 100?",
                expression = "40 + 100",
                canonicalAnswer = "140",
                acceptedAliases = listOf("140.0"),
                numericValue = 140.0,
                hint = "Some 40 à centena 100.",
                explanation = "40 + 100 = 140."
            ),
            MathQuestion(
                id = "easy_4",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 15 − 7?",
                expression = "15 − 7",
                canonicalAnswer = "8",
                acceptedAliases = listOf("8.0", "oito"),
                numericValue = 8.0,
                hint = "Conte quantos faltam de 7 para chegar a 15.",
                explanation = "15 − 7 = 8."
            ),
            MathQuestion(
                id = "easy_5",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 50 ÷ 2?",
                expression = "50 ÷ 2",
                canonicalAnswer = "25",
                acceptedAliases = listOf("25.0"),
                numericValue = 25.0,
                hint = "Qual é a metade de 50?",
                explanation = "50 ÷ 2 = 25."
            ),
            MathQuestion(
                id = "easy_6",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 9 × 6?",
                expression = "9 × 6",
                canonicalAnswer = "54",
                acceptedAliases = listOf("54.0"),
                numericValue = 54.0,
                hint = "Faça 10 × 6 e subtraia 6.",
                explanation = "9 × 6 = 60 − 6 = 54."
            ),
            MathQuestion(
                id = "easy_7",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 120 − 45?",
                expression = "120 − 45",
                canonicalAnswer = "75",
                acceptedAliases = listOf("75.0"),
                numericValue = 75.0,
                hint = "Subtraia 40 primeiro (80) e depois subtraia 5.",
                explanation = "120 − 45 = 75."
            ),
            MathQuestion(
                id = "easy_8",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 25 + 75?",
                expression = "25 + 75",
                canonicalAnswer = "100",
                acceptedAliases = listOf("100.0", "cem"),
                numericValue = 100.0,
                hint = "20 + 70 = 90 e 5 + 5 = 10.",
                explanation = "25 + 75 = 100."
            ),
            MathQuestion(
                id = "easy_9",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 8 × 7?",
                expression = "8 × 7",
                canonicalAnswer = "56",
                acceptedAliases = listOf("56.0"),
                numericValue = 56.0,
                hint = "Lembre da sequência 5, 6, 7, 8 → 56 = 7 × 8.",
                explanation = "8 × 7 = 56."
            ),
            MathQuestion(
                id = "easy_10",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 36 ÷ 4?",
                expression = "36 ÷ 4",
                canonicalAnswer = "9",
                acceptedAliases = listOf("9.0", "nove"),
                numericValue = 9.0,
                hint = "Qual número vezes 4 dá 36?",
                explanation = "36 ÷ 4 = 9, pois 9 × 4 = 36."
            ),
            MathQuestion(
                id = "easy_11",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 14 + 26?",
                expression = "14 + 26",
                canonicalAnswer = "40",
                acceptedAliases = listOf("40.0", "quarenta"),
                numericValue = 40.0,
                hint = "10 + 20 = 30 e 4 + 6 = 10.",
                explanation = "14 + 26 = 40."
            ),
            MathQuestion(
                id = "easy_12",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EASY,
                prompt = "Quanto é 100 − 35?",
                expression = "100 − 35",
                canonicalAnswer = "65",
                acceptedAliases = listOf("65.0"),
                numericValue = 65.0,
                hint = "100 − 30 = 70, depois tire 5.",
                explanation = "100 − 35 = 65."
            ),

            // ==================== CÁLCULO ====================
            MathQuestion(
                id = "calc_1",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.HARD,
                prompt = "Calcule o valor exato do limite abaixo.",
                expression = "lim (x→0) [ (eˣ − 1 − x) / x² ]",
                canonicalAnswer = "1/2",
                acceptedAliases = listOf("0.5", "0,5", ".5", "0.50"),
                numericValue = 0.5,
                hint = "Aplique a regra de L'Hôpital duas vezes ou expanda eˣ em série de Taylor até o termo x².",
                explanation = "Pela série de Taylor, eˣ = 1 + x + x²/2 + x³/6 + …\n" +
                    "Subtraindo (1 + x), obtemos x²/2 + x³/6 + …\n" +
                    "Dividindo por x² e tomando x → 0, o limite é 1/2."
            ),
            MathQuestion(
                id = "calc_2",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.HARD,
                prompt = "Determine o valor exato da integral definida:",
                expression = "∫₀¹ x · eˣ dx",
                canonicalAnswer = "1",
                acceptedAliases = listOf("1.0", "1,0", "+1"),
                numericValue = 1.0,
                hint = "Use integração por partes com u = x e dv = eˣ dx.",
                explanation = "Com u = x e dv = eˣ dx, temos du = dx e v = eˣ.\n" +
                    "∫ x·eˣ dx = x·eˣ − eˣ = (x − 1)eˣ.\n" +
                    "Avaliando de 0 a 1: (1−1)e¹ − (0−1)e⁰ = 0 − (−1) = 1."
            ),
            MathQuestion(
                id = "calc_3",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.EXTREME,
                prompt = "Problema de Basileia: qual é a soma exata da série infinita abaixo?",
                expression = "∑ (n=1→∞) 1 / n²",
                canonicalAnswer = "pi^2/6",
                acceptedAliases = listOf("π^2/6", "pi²/6", "π²/6", "(pi^2)/6", "(π^2)/6", "pi*pi/6"),
                hint = "Resolvido por Leonhard Euler usando a fatoração em produto infinito de sen(x)/x.",
                explanation = "Expandindo sen(x)/x = 1 − x²/3! + x⁴/5! − … e comparando o coeficiente de x² com o produto infinito ∏(1 − x²/(n²π²)), concluímos que:\n" +
                    "∑ (1/n²) = π² / 6 ≈ 1,64493."
            ),
            MathQuestion(
                id = "calc_4",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.EXTREME,
                prompt = "Calcule a clássica Integral de Dirichlet:",
                expression = "∫₀^∞ (sen(x) / x) dx",
                canonicalAnswer = "pi/2",
                acceptedAliases = listOf("π/2", "0.5*pi", "0,5*pi", "0.5pi"),
                hint = "Pode ser resolvida por diferenciação sob o sinal de integral (técnica de Feynman) ou análise complexa.",
                explanation = "Introduzindo I(a) = ∫₀^∞ e⁻ᵃˣ (sen(x)/x) dx, temos I'(a) = −∫₀^∞ e⁻ᵃˣ sen(x) dx = −1/(1+a²).\n" +
                    "Logo I(a) = −arctan(a) + C. Como I(∞) = 0, C = π/2.\n" +
                    "Fazendo a → 0⁺, obtemos ∫₀^∞ (sen(x)/x) dx = π/2."
            ),
            MathQuestion(
                id = "calc_5",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Determine o valor exato da Integral Gaussiana em toda a reta real:",
                expression = "∫₋∞^∞ e⁻ˣ² dx",
                canonicalAnswer = "sqrt(pi)",
                acceptedAliases = listOf("√pi", "√π", "sqrt(π)", "pi^(1/2)", "π^(1/2)", "raiz(pi)", "raiz(π)"),
                hint = "Eleve a integral ao quadrado, escreva em duas variáveis (x, y) e mude para coordenadas polares.",
                explanation = "Seja I = ∫₋∞^∞ e⁻ˣ² dx. Então I² = ∬ e⁻⁽ˣ²⁺ʸ²⁾ dx dy.\n" +
                    "Em coordenadas polares: I² = ∫₀^(2π) ∫₀^∞ e⁻ʳ² · r dr dθ = 2π · (1/2) = π.\n" +
                    "Como I > 0, temos I = √π."
            ),
            MathQuestion(
                id = "calc_6",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Calcule o valor exato da função zeta de Riemann ζ(4):",
                expression = "∑ (n=1→∞) 1 / n⁴",
                canonicalAnswer = "pi^4/90",
                acceptedAliases = listOf("π^4/90", "pi⁴/90", "π⁴/90", "(pi^4)/90", "(π^4)/90"),
                hint = "Use a série de Fourier de f(x) = x² em [−π, π] e aplique a identidade de Parseval.",
                explanation = "Na série de Fourier de x² em [−π, π], a₀/2 = π²/3 e aₙ = 4(−1)ⁿ/n².\n" +
                    "Pela identidade de Parseval: (1/π)∫₋π^π x⁴ dx = 2(π²/3)² + ∑ (16/n⁴).\n" +
                    "Simplificando: 2π⁴/5 − 2π⁴/9 = 8π⁴/45 = 16·ζ(4) ⇒ ζ(4) = π⁴/90."
            ),
            MathQuestion(
                id = "calc_7",
                topic = MathTopic.CALCULUS,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Encontre o valor exato do limite envolvendo o número de Euler e:",
                expression = "lim (n→∞) n · [ (1 + 1/n)ⁿ − e ]",
                canonicalAnswer = "-e/2",
                acceptedAliases = listOf("-e / 2", "-(e/2)", "-0.5e", "-0,5e", "-0.5*e"),
                hint = "Escreva (1 + 1/n)ⁿ = exp(n · ln(1 + 1/n)) e expanda o logaritmo até segunda ordem.",
                explanation = "Sabemos que ln(1 + 1/n) = 1/n − 1/(2n²) + O(1/n³).\n" +
                    "Logo n·ln(1 + 1/n) = 1 − 1/(2n) + O(1/n²).\n" +
                    "Aplicando exp: (1 + 1/n)ⁿ = e · (1 − 1/(2n) + O(1/n²)) = e − e/(2n) + O(1/n²).\n" +
                    "Multiplicando por n após subtrair e, o limite é −e/2."
            ),

            // ==================== TEORIA DOS NÚMEROS ====================
            MathQuestion(
                id = "nt_1",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.HARD,
                prompt = "Qual é o resto da divisão de 3¹⁰⁰ por 7?",
                expression = "3¹⁰⁰ mod 7",
                canonicalAnswer = "4",
                acceptedAliases = listOf("4.0", "quatro"),
                numericValue = 4.0,
                hint = "Use o Pequeno Teorema de Fermat: como 7 é primo e não divide 3, 3⁶ ≡ 1 (mod 7).",
                explanation = "Pelo Pequeno Teorema de Fermat, 3⁶ ≡ 1 (mod 7).\n" +
                    "Dividindo o expoente: 100 = 6·16 + 4.\n" +
                    "Portanto 3¹⁰⁰ ≡ (3⁶)¹⁶ · 3⁴ ≡ 1 · 81 ≡ 4 (mod 7)."
            ),
            MathQuestion(
                id = "nt_2",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.HARD,
                prompt = "Calcule φ(72), o número de inteiros entre 1 e 72 coprimos com 72 (função totiente de Euler).",
                expression = "φ(72)",
                canonicalAnswer = "24",
                acceptedAliases = listOf("24.0"),
                numericValue = 24.0,
                hint = "Fatore 72 em números primos e use φ(n) = n · ∏(1 − 1/p).",
                explanation = "72 = 2³ · 3².\n" +
                    "Logo φ(72) = 72 · (1 − 1/2) · (1 − 1/3) = 72 · (1/2) · (2/3) = 24."
            ),
            MathQuestion(
                id = "nt_3",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.EXTREME,
                prompt = "Qual é o último algarismo (dígito das unidades) da torre de potências abaixo?",
                expression = "7^(7⁷) mod 10",
                canonicalAnswer = "3",
                acceptedAliases = listOf("3.0", "três", "tres"),
                numericValue = 3.0,
                hint = "As potências de 7 (mod 10) têm ciclo de período 4. Primeiro encontre 7⁷ (mod 4).",
                explanation = "Ciclo das unidades de 7ᵏ: 7, 9, 3, 1 (período 4).\n" +
                    "Como 7 ≡ −1 (mod 4), temos 7⁷ ≡ (−1)⁷ ≡ −1 ≡ 3 (mod 4).\n" +
                    "Assim 7^(7⁷) ≡ 7³ = 343 ≡ 3 (mod 10)."
            ),
            MathQuestion(
                id = "nt_4",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.EXTREME,
                prompt = "Com quantos zeros consecutivos termina o número 1000! (fatorial de 1000)?",
                expression = "v₅(1000!)",
                canonicalAnswer = "249",
                acceptedAliases = listOf("249.0"),
                numericValue = 249.0,
                hint = "Aplique a fórmula de Legendre para contar o expoente do fator primo 5 em 1000!.",
                explanation = "Pela fórmula de Legendre:\n" +
                    "⌊1000/5⌋ + ⌊1000/25⌋ + ⌊1000/125⌋ + ⌊1000/625⌋\n" +
                    "= 200 + 40 + 8 + 1 = 249 zeros finais."
            ),
            MathQuestion(
                id = "nt_5",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.EXTREME,
                prompt = "Qual é o resto da divisão de 16! por 17?",
                expression = "16! mod 17",
                canonicalAnswer = "16",
                acceptedAliases = listOf("16.0"),
                numericValue = 16.0,
                hint = "Lembre-se do Teorema de Wilson para um número primo p.",
                explanation = "Pelo Teorema de Wilson, para todo primo p vale (p − 1)! ≡ −1 (mod p).\n" +
                    "Como 17 é primo: 16! ≡ −1 ≡ 16 (mod 17)."
            ),
            MathQuestion(
                id = "nt_6",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Sem calcular o fatorial, encontre o resto da divisão de 15! por 17.",
                expression = "15! mod 17",
                canonicalAnswer = "1",
                acceptedAliases = listOf("1.0"),
                numericValue = 1.0,
                hint = "Parta do Teorema de Wilson: 16 · 15! ≡ −1 (mod 17).",
                explanation = "Pelo Teorema de Wilson, 16! ≡ −1 (mod 17).\n" +
                    "Como 16! = 16 · 15! e 16 ≡ −1 (mod 17), temos:\n" +
                    "(−1) · 15! ≡ −1 (mod 17) ⇒ 15! ≡ 1 (mod 17)."
            ),
            MathQuestion(
                id = "nt_7",
                topic = MathTopic.NUMBER_THEORY,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Quantos divisores inteiros positivos do número N são quadrados perfeitos?",
                expression = "N = 2¹⁰ · 3⁵ · 5³",
                canonicalAnswer = "36",
                acceptedAliases = listOf("36.0"),
                numericValue = 36.0,
                hint = "Um divisor é quadrado perfeito se e somente se todos os seus expoentes primos forem pares.",
                explanation = "Para cada fator primo, escolhemos apenas expoentes pares:\n" +
                    "• Para 2: {0, 2, 4, 6, 8, 10} → 6 opções\n" +
                    "• Para 3: {0, 2, 4} → 3 opções\n" +
                    "• Para 5: {0, 2} → 2 opções\n" +
                    "Total = 6 × 3 × 2 = 36 divisores."
            ),

            // ==================== COMBINATÓRIA ====================
            MathQuestion(
                id = "comb_1",
                topic = MathTopic.COMBINATORICS,
                difficulty = Difficulty.HARD,
                prompt = "De quantas maneiras 5 pessoas podem sentar-se em fila sem que Ana e Bia fiquem juntas?",
                expression = "5! − 4! · 2!",
                canonicalAnswer = "72",
                acceptedAliases = listOf("72.0"),
                numericValue = 72.0,
                hint = "Calcule o total de filas e subtraia os casos em que Ana e Bia são tratadas como um único bloco.",
                explanation = "Total de permutações: 5! = 120.\n" +
                    "Casos com Ana e Bia juntas (bloco de 2): 4! × 2! = 24 × 2 = 48.\n" +
                    "Maneiras válidas: 120 − 48 = 72."
            ),
            MathQuestion(
                id = "comb_2",
                topic = MathTopic.COMBINATORICS,
                difficulty = Difficulty.HARD,
                prompt = "Quantos anagramas distintos existem para a palavra MATEMATICA?",
                expression = "10! / (3! · 2! · 2!)",
                canonicalAnswer = "151200",
                acceptedAliases = listOf("151.200", "151 200"),
                numericValue = 151200.0,
                hint = "Conte a multiplicidade de cada letra repetida: A (3), M (2), T (2).",
                explanation = "A palavra tem 10 letras com repetições: A (3×), M (2×), T (2×).\n" +
                    "P = 10! / (3! · 2! · 2!) = 3.628.800 / 24 = 151.200 anagramas."
            ),
            MathQuestion(
                id = "comb_3",
                topic = MathTopic.COMBINATORICS,
                difficulty = Difficulty.EXTREME,
                prompt = "De quantas formas distintas podemos parear corretamente 4 pares de parênteses (4º número de Catalan)?",
                expression = "C₄ = (1/5) · C(8, 4)",
                canonicalAnswer = "14",
                acceptedAliases = listOf("14.0"),
                numericValue = 14.0,
                hint = "A fórmula fechada dos números de Catalan é Cₙ = (1/(n+1)) · (2n escolhe n).",
                explanation = "Para n = 4:\n" +
                    "C(8, 4) = (8×7×6×5) / (4×3×2×1) = 70.\n" +
                    "C₄ = 70 / 5 = 14 sequências balanceadas."
            ),
            MathQuestion(
                id = "comb_4",
                topic = MathTopic.COMBINATORICS,
                difficulty = Difficulty.EXTREME,
                prompt = "Quantas permutações caóticas (desarranjos D₅) de 5 elementos existem, nas quais nenhum elemento ocupa sua posição original?",
                expression = "D₅ = 5! · ∑ (−1)ᵏ/k!",
                canonicalAnswer = "44",
                acceptedAliases = listOf("44.0"),
                numericValue = 44.0,
                hint = "Use a recorrência Dₙ = (n−1)(Dₙ₋₁ + Dₙ₋₂) ou Dₙ = n·Dₙ₋₁ + (−1)ⁿ.",
                explanation = "Calculando recursivamente:\n" +
                    "D₁ = 0, D₂ = 1, D₃ = 2, D₄ = 9.\n" +
                    "Logo D₅ = 5 · 9 + (−1)⁵ = 45 − 1 = 44 desarranjos."
            ),
            MathQuestion(
                id = "comb_5",
                topic = MathTopic.COMBINATORICS,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Quantas soluções inteiras não negativas possui a equação abaixo com a restrição x₁ ≤ 4?",
                expression = "x₁ + x₂ + x₃ + x₄ = 12,  x₁ ≤ 4",
                canonicalAnswer = "335",
                acceptedAliases = listOf("335.0"),
                numericValue = 335.0,
                hint = "Use o método de bolas e urnas (combinatória com repetição) e subtraia os casos com x₁ ≥ 5.",
                explanation = "Total sem restrição: C(12+4−1, 3) = C(15, 3) = 455.\n" +
                    "Para x₁ ≥ 5, faça y₁ = x₁ − 5 ≥ 0: y₁ + x₂ + x₃ + x₄ = 7 ⇒ C(10, 3) = 120.\n" +
                    "Soluções válidas: 455 − 120 = 335."
            ),

            // ==================== GEOMETRIA ====================
            MathQuestion(
                id = "geo_1",
                topic = MathTopic.GEOMETRY,
                difficulty = Difficulty.HARD,
                prompt = "Em um triângulo retângulo de catetos 5 e 12, qual é o raio da circunferência inscrita (inraio)?",
                expression = "r = (a + b − c) / 2",
                canonicalAnswer = "2",
                acceptedAliases = listOf("2.0", "dois"),
                numericValue = 2.0,
                hint = "Primeiro encontre a hipotenusa pelo Teorema de Pitágoras.",
                explanation = "A hipotenusa é c = √(5² + 12²) = √169 = 13.\n" +
                    "Num triângulo retângulo, r = (a + b − c)/2 = (5 + 12 − 13)/2 = 2."
            ),
            MathQuestion(
                id = "geo_2",
                topic = MathTopic.GEOMETRY,
                difficulty = Difficulty.EXTREME,
                prompt = "Calcule a área exata de um triângulo cujos lados medem 13, 14 e 15.",
                expression = "Lados: 13, 14, 15",
                canonicalAnswer = "84",
                acceptedAliases = listOf("84.0"),
                numericValue = 84.0,
                hint = "Use a fórmula de Heron: A = √[s(s−a)(s−b)(s−c)], onde s é o semiperímetro.",
                explanation = "Semiperímetro: s = (13 + 14 + 15) / 2 = 21.\n" +
                    "A = √(21 · (21−13) · (21−14) · (21−15)) = √(21 · 8 · 7 · 6) = √7056 = 84."
            ),
            MathQuestion(
                id = "geo_3",
                topic = MathTopic.GEOMETRY,
                difficulty = Difficulty.EXTREME,
                prompt = "Quantas diagonais espaciais possui um icosaedro regular (12 vértices, 30 arestas e 20 faces triangulares)?",
                expression = "C(12, 2) − 30",
                canonicalAnswer = "36",
                acceptedAliases = listOf("36.0"),
                numericValue = 36.0,
                hint = "Como todas as faces são triângulos, nenhuma diagonal pertence a uma face.",
                explanation = "O total de segmentos ligando 2 vértices é C(12, 2) = 66.\n" +
                    "Subtraindo as 30 arestas, e como faces triangulares não têm diagonais faciais:\n" +
                    "66 − 30 = 36 diagonais espaciais."
            ),
            MathQuestion(
                id = "geo_4",
                topic = MathTopic.GEOMETRY,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Qual é o raio R da esfera circunscrita a um tetraedro regular de aresta a = √6?",
                expression = "R = a·√6 / 4  (a = √6)",
                canonicalAnswer = "3/2",
                acceptedAliases = listOf("1.5", "1,5", "6/4"),
                numericValue = 1.5,
                hint = "A altura do tetraedro é h = a·√6 / 3, e o centro da esfera circunscrita fica a 3/4 da altura a partir do vértice.",
                explanation = "Para um tetraedro regular de aresta a:\n" +
                    "R = (3/4)·h = (3/4)·(a√6/3) = a√6/4.\n" +
                    "Substituindo a = √6: R = (√6 · √6) / 4 = 6/4 = 3/2 = 1,5."
            ),

            // ==================== ÁLGEBRA ====================
            MathQuestion(
                id = "alg_1",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.HARD,
                prompt = "Sabendo que x + 1/x = 3, determine o valor exato de x³ + 1/x³.",
                expression = "x + 1/x = 3  ⇒  x³ + 1/x³ = ?",
                canonicalAnswer = "18",
                acceptedAliases = listOf("18.0"),
                numericValue = 18.0,
                hint = "Eleve ambos os lados de (x + 1/x) = 3 ao cubo e expanda.",
                explanation = "(x + 1/x)³ = x³ + 1/x³ + 3(x + 1/x).\n" +
                    "Logo 3³ = x³ + 1/x³ + 3·3 ⇒ 27 = x³ + 1/x³ + 9 ⇒ x³ + 1/x³ = 18."
            ),
            MathQuestion(
                id = "alg_2",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.HARD,
                prompt = "Simplifique o produto telescópico de logaritmos abaixo:",
                expression = "log₂(3) · log₃(4) · log₄(5) · … · log₆₃(64)",
                canonicalAnswer = "6",
                acceptedAliases = listOf("6.0", "seis"),
                numericValue = 6.0,
                hint = "Converta todos os fatores para a mesma base usando logₐ(b) = ln(b) / ln(a).",
                explanation = "Pela mudança de base, o produto vira:\n" +
                    "(ln 3 / ln 2) · (ln 4 / ln 3) · … · (ln 64 / ln 63) = ln 64 / ln 2 = log₂(64) = 6."
            ),
            MathQuestion(
                id = "alg_3",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EXTREME,
                prompt = "Se i = √−1, qual é o valor principal (real!) da potência complexa iⁱ?",
                expression = "iⁱ",
                canonicalAnswer = "e^(-pi/2)",
                acceptedAliases = listOf(
                    "e^(-π/2)",
                    "e^-pi/2",
                    "e^-π/2",
                    "exp(-pi/2)",
                    "exp(-π/2)",
                    "e^(-0.5pi)",
                    "e^(-0,5pi)"
                ),
                hint = "Escreva i na forma exponencial de Euler: i = e^(i·π/2).",
                explanation = "Usando a fórmula de Euler, o valor principal de i é e^(iπ/2).\n" +
                    "Elevando à potência i:\n" +
                    "iⁱ = (e^(iπ/2))ⁱ = e^(i²·π/2) = e^(−π/2) ≈ 0,20788."
            ),
            MathQuestion(
                id = "alg_4",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.EXTREME,
                prompt = "Sejam a, b e c as raízes da cúbica abaixo. Calcule a² + b² + c².",
                expression = "x³ − 5x² + 7x − 2 = 0",
                canonicalAnswer = "11",
                acceptedAliases = listOf("11.0"),
                numericValue = 11.0,
                hint = "Use as relações de Girard (Vieta) e a identidade (a+b+c)² = a²+b²+c² + 2(ab+bc+ca).",
                explanation = "Por Girard: a+b+c = 5 e ab+bc+ca = 7.\n" +
                    "Logo a² + b² + c² = 5² − 2·7 = 25 − 14 = 11."
            ),
            MathQuestion(
                id = "alg_5",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Calcule o determinante desta matriz 3×3 de Vandermonde:",
                expression = "det [[1, 1, 1], [1, 2, 4], [1, 4, 16]]",
                canonicalAnswer = "6",
                acceptedAliases = listOf("6.0", "seis"),
                numericValue = 6.0,
                hint = "O determinante de Vandermonde para (x₁, x₂, x₃) vale (x₂−x₁)(x₃−x₁)(x₃−x₂).",
                explanation = "Com x₁ = 1, x₂ = 2 e x₃ = 4:\n" +
                    "det = (2 − 1)(4 − 1)(4 − 2) = 1 × 3 × 2 = 6."
            ),
            MathQuestion(
                id = "alg_6",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Sejam r₁, r₂ e r₃ as raízes complexas de x³ − x − 1 = 0. Calcule a soma das quartas potências.",
                expression = "r₁⁴ + r₂⁴ + r₃⁴",
                canonicalAnswer = "2",
                acceptedAliases = listOf("2.0", "dois"),
                numericValue = 2.0,
                hint = "Use as somas de Newton ou substitua r³ = r + 1 para rebaixar r⁴ = r² + r.",
                explanation = "Por Girard: p₁ = r₁+r₂+r₃ = 0 e e₂ = r₁r₂+r₁r₃+r₂r₃ = −1.\n" +
                    "Logo p₂ = p₁² − 2e₂ = 0 − 2(−1) = 2.\n" +
                    "Como cada raiz satisfaz r⁴ = r² + r, somando nas 3 raízes:\n" +
                    "p₄ = p₂ + p₁ = 2 + 0 = 2."
            ),
            MathQuestion(
                id = "alg_7",
                topic = MathTopic.ALGEBRA,
                difficulty = Difficulty.IMPOSSIBLE,
                prompt = "Se x + y = 2 e x² + y² = 10, calcule o valor exato de x⁵ + y⁵.",
                expression = "x + y = 2,  x² + y² = 10  ⇒  x⁵ + y⁵ = ?",
                canonicalAnswer = "242",
                acceptedAliases = listOf("242.0"),
                numericValue = 242.0,
                hint = "Encontre xy = −3 e construa a recorrência pₙ = 2pₙ₋₁ + 3pₙ₋₂ (ou encontre diretamente as raízes).",
                explanation = "Temos (x+y)² = x²+y² + 2xy ⇒ 4 = 10 + 2xy ⇒ xy = −3.\n" +
                    "Assim x e y são raízes de t² − 2t − 3 = (t−3)(t+1) = 0.\n" +
                    "Portanto {x, y} = {3, −1}, logo x⁵ + y⁵ = 3⁵ + (−1)⁵ = 243 − 1 = 242."
            )
        )
    }
}
