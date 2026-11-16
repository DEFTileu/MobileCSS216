package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Tone

/** The heart of an excuse: what (allegedly) happened, written for one situation and absurdity level. */
data class CoreTemplate(
    val categoryId: String,
    val absurdity: Int,
    val text: String,
)

/**
 * Wraps a core in a tone of voice. [pattern] must contain `{core}` (sentence as written) or
 * `{core_lc}` (first letter lowercased) and may contain `{garnish}`.
 */
data class ToneFrame(
    val tone: Tone,
    val pattern: String,
) {
    init {
        require(CORE in pattern || CORE_LC in pattern) { "Tone frame must contain {core} or {core_lc}: $pattern" }
    }

    val usesGarnish: Boolean get() = GARNISH in pattern

    companion object {
        const val CORE = "{core}"
        const val CORE_LC = "{core_lc}"
        const val GARNISH = "{garnish}"
    }
}

/**
 * Immutable collection of templates. New content is added by building another catalog and
 * combining it with [plus]; the generator never needs to change.
 */
data class TemplateCatalog(
    val cores: List<CoreTemplate>,
    val frames: List<ToneFrame>,
    val garnishes: List<String>,
    val escalations: List<String>,
) {
    operator fun plus(other: TemplateCatalog) = TemplateCatalog(
        cores = cores + other.cores,
        frames = frames + other.frames,
        garnishes = garnishes + other.garnishes,
        escalations = escalations + other.escalations,
    )

    /**
     * Cores for a situation at an absurdity level. Falls back to the closest level written for that
     * situation, then to the general emergency situation, so every request has material.
     */
    fun coresFor(categoryId: String, absurdity: Int): List<CoreTemplate> {
        val level = Absurdity.coerce(absurdity)
        val forCategory = cores.filter { it.categoryId == categoryId }
        val pool = forCategory.ifEmpty { cores.filter { it.categoryId == Categories.GENERAL } }.ifEmpty { cores }
        if (pool.isEmpty()) return emptyList()
        val exact = pool.filter { it.absurdity == level }
        if (exact.isNotEmpty()) return exact
        val nearest = pool.minOf { kotlin.math.abs(it.absurdity - level) }
        return pool.filter { kotlin.math.abs(it.absurdity - level) == nearest }
    }

    fun framesFor(tone: Tone): List<ToneFrame> = frames.filter { it.tone == tone }
}
