package com.example.gjcookbook.data.model

data class CookTimer(
    val id: String,
    val label: String,
    val durationMs: Long,
    val endsAtEpochMs: Long,
) {
    fun remainingMs(now: Long = System.currentTimeMillis()): Long =
        (endsAtEpochMs - now).coerceAtLeast(0L)

    val isFinished: Boolean get() = remainingMs() <= 0L
}

object StepTimeParser {
    private val patterns = listOf(
        Regex("""(\d+)\s*分钟"""),
        Regex("""约\s*(\d+)\s*分"""),
        Regex("""(\d+)\s*min""", RegexOption.IGNORE_CASE),
    )

    fun defaultMinutes(stepText: String): Int? {
        for (pattern in patterns) {
            val match = pattern.find(stepText) ?: continue
            val value = match.groupValues.getOrNull(1)?.toIntOrNull() ?: continue
            if (value in 1..240) return value
        }
        return null
    }
}
