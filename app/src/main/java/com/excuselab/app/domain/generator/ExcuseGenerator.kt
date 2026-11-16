package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.ExcuseRequest
import com.excuselab.app.domain.model.GeneratedExcuse
import kotlin.random.Random

/**
 * Offline excuse engine. Picks a core matching the situation and absurdity level, then wraps it in a
 * frame for the requested tone. Randomness is injected so tests can run deterministically.
 */
class ExcuseGenerator(
    private val catalog: TemplateCatalog = DefaultTemplates.catalog,
    private val random: Random = Random.Default,
) {

    /**
     * Generates an excuse. When [previousText] is given and another combination exists, the result is
     * guaranteed to differ from it.
     */
    fun generate(request: ExcuseRequest, previousText: String? = null): GeneratedExcuse {
        val level = Absurdity.coerce(request.absurdity)
        val cores = catalog.coresFor(request.categoryId, level)
        val frames = catalog.framesFor(request.tone).ifEmpty { listOf(ToneFrame(request.tone, ToneFrame.CORE)) }
        check(cores.isNotEmpty()) { "Template catalog has no excuses" }

        var text = compose(cores.random(random), frames.random(random))
        var attempts = 0
        while (text == previousText && attempts < MAX_RANDOM_ATTEMPTS) {
            text = compose(cores.random(random), frames.random(random))
            attempts++
        }
        if (text == previousText) {
            text = firstDifferentCombination(cores, frames, previousText) ?: text
        }
        return GeneratedExcuse(text = text, categoryId = request.categoryId, tone = request.tone, absurdity = level)
    }

    /**
     * Raises absurdity by one level and regenerates. Once the maximum is reached the excuse keeps
     * escalating by appending an extra twist.
     */
    fun makeItWorse(previous: GeneratedExcuse): GeneratedExcuse {
        val alreadyMax = previous.absurdity >= Absurdity.MAX
        val request = ExcuseRequest(previous.categoryId, previous.tone, Absurdity.coerce(previous.absurdity + 1))
        val next = generate(request, previousText = previous.text)
        if (!alreadyMax || catalog.escalations.isEmpty()) return next
        val escalated = "${next.text} ${catalog.escalations.random(random)}"
        return next.copy(text = escalated)
    }

    private fun compose(core: CoreTemplate, frame: ToneFrame): String {
        var result = frame.pattern
            .replace(ToneFrame.CORE_LC, lowercaseFirst(core.text))
            .replace(ToneFrame.CORE, core.text)
        if (frame.usesGarnish) {
            val garnish = if (catalog.garnishes.isEmpty()) "" else catalog.garnishes.random(random)
            result = result.replace(ToneFrame.GARNISH, garnish)
        }
        return result.replace(Regex("\\s+"), " ").trim()
    }

    private fun firstDifferentCombination(
        cores: List<CoreTemplate>,
        frames: List<ToneFrame>,
        previousText: String?,
    ): String? {
        for (core in cores) {
            for (frame in frames) {
                val candidate = compose(core, frame)
                if (candidate != previousText) return candidate
            }
        }
        return null
    }

    companion object {
        private const val MAX_RANDOM_ATTEMPTS = 24

        /** Lowercases the first letter unless it is the pronoun "I" (as in "I", "I'm", "I've"). */
        internal fun lowercaseFirst(text: String): String {
            if (text.isEmpty()) return text
            val keepCapital = text.startsWith("I ") || text.startsWith("I'") || text == "I"
            return if (keepCapital) text else text.replaceFirstChar { it.lowercaseChar() }
        }
    }
}
