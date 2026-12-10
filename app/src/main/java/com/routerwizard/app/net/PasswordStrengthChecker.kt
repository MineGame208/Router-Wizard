package com.routerwizard.app.net

/** Уровень стойкости пароля. */
enum class PasswordStrength { VERY_WEAK, WEAK, MEDIUM, STRONG, VERY_STRONG }

/** Причина, влияющая на оценку. */
enum class PasswordIssue { TOO_SHORT, ONLY_DIGITS, COMMON_WORD, REPEATED, SEQUENCE, NO_VARIETY, NO_DIGITS, NO_LETTERS }

data class PasswordAssessment(
    val strength: PasswordStrength,
    val score: Int, // 0..100
    val issues: List<PasswordIssue>,
)

/** Оценка стойкости пароля Wi-Fi без сохранения самого пароля. */
object PasswordStrengthChecker {

    private val commonWords = listOf(
        "password", "пароль", "qwerty", "1234", "123456", "12345678", "admin",
        "wifi", "вайфай", "router", "роутер", "internet", "internet1", "welcome",
        "iloveyou", "letmein", "abc123", "111111", "000000", "qwerty123",
    )

    fun assess(password: String): PasswordAssessment {
        val issues = ArrayList<PasswordIssue>()
        val p = password
        var score = 0

        if (p.length < 8) issues += PasswordIssue.TOO_SHORT
        if (p.isNotEmpty() && p.all { it.isDigit() }) issues += PasswordIssue.ONLY_DIGITS
        val lower = p.lowercase()
        if (commonWords.any { lower.contains(it) }) issues += PasswordIssue.COMMON_WORD
        if (hasRun(p)) issues += PasswordIssue.REPEATED
        if (hasSequence(p)) issues += PasswordIssue.SEQUENCE

        // Базовая энтропия по набору символов.
        var pool = 0
        val hasLower = p.any { it.isLowerCase() }
        val hasUpper = p.any { it.isUpperCase() }
        val hasDigit = p.any { it.isDigit() }
        val hasSymbol = p.any { !it.isLetterOrDigit() }
        if (hasLower) pool += 26
        if (hasUpper) pool += 26
        if (hasDigit) pool += 10
        if (hasSymbol) pool += 33
        if (!hasDigit && !hasSymbol) issues += PasswordIssue.NO_DIGITS
        if (p.isNotEmpty() && !hasLower && !hasUpper) issues += PasswordIssue.NO_LETTERS
        if (listOf(hasLower, hasUpper, hasDigit, hasSymbol).count { it } < 3) issues += PasswordIssue.NO_VARIETY

        val length = p.length
        score = when {
            pool == 0 || length == 0 -> 0
            else -> {
                // Упрощённая энтропия (биты) → очки.
                val entropy = length * (Math.log(pool.toDouble()) / Math.log(2.0))
                (entropy / 1.2).toInt().coerceIn(0, 100)
            }
        }

        if (issues.contains(PasswordIssue.TOO_SHORT)) score = minOf(score, 25)
        if (issues.contains(PasswordIssue.ONLY_DIGITS)) score = minOf(score, 15)
        if (issues.contains(PasswordIssue.COMMON_WORD)) score = minOf(score, 20)
        if (issues.contains(PasswordIssue.SEQUENCE)) score = minOf(score, 35)
        if (issues.contains(PasswordIssue.REPEATED)) score = minOf(score, 40)

        val strength = when {
            score < 25 -> PasswordStrength.VERY_WEAK
            score < 45 -> PasswordStrength.WEAK
            score < 65 -> PasswordStrength.MEDIUM
            score < 85 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
        return PasswordAssessment(strength, score, issues)
    }

    private fun hasRun(s: String): Boolean {
        var run = 1
        for (i in 1 until s.length) {
            if (s[i] == s[i - 1]) run++ else run = 1
            if (run >= 3) return true
        }
        return false
    }

    private fun hasSequence(s: String): Boolean {
        var up = 1
        var down = 1
        for (i in 1 until s.length) {
            val d = s[i].code - s[i - 1].code
            if (d == 1) up++ else up = 1
            if (d == -1) down++ else down = 1
            if (up >= 4 || down >= 4) return true
        }
        return false
    }
}
