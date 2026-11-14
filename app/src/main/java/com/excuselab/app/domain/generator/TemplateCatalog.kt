package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Tone

data class CoreTemplate(
    val categoryId: String,
    val absurdity: Int,
    val text: String,
)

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
