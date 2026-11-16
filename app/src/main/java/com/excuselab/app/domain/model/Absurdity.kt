package com.excuselab.app.domain.model

/** How believable the excuse is. Level 1 is almost believable, level 5 is absolute nonsense. */
object Absurdity {
    const val MIN = 1
    const val MAX = 5
    const val DEFAULT = 2

    fun coerce(level: Int): Int = level.coerceIn(MIN, MAX)

    fun label(level: Int): String = when (coerce(level)) {
        1 -> "Almost believable"
        2 -> "Suspicious"
        3 -> "Questionable"
        4 -> "Extremely absurd"
        else -> "Absolute nonsense"
    }
}
