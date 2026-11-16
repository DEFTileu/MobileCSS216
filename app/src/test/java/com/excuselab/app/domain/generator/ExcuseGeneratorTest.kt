package com.excuselab.app.domain.generator

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.ExcuseRequest
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.Tone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExcuseGeneratorTest {

    private val catalog = DefaultTemplates.catalog

    private fun coreTexts(categoryId: String, level: Int) = catalog.coresFor(categoryId, level).map { it.text }

    @Test
    fun everyCategoryHasCoresForEveryLevel() {
        Categories.all.forEach { category ->
            for (level in Absurdity.MIN..Absurdity.MAX) {
                val exact = catalog.cores.filter { it.categoryId == category.id && it.absurdity == level }
                assertTrue("${category.id} level $level has fewer than 2 cores", exact.size >= 2)
            }
        }
    }

    @Test
    fun everyToneHasFrames() {
        Tone.entries.forEach { tone -> assertTrue(catalog.framesFor(tone).isNotEmpty()) }
    }

    @Test
    fun generatedExcuseUsesRequestedCategoryAndLevel() {
        val generator = ExcuseGenerator(random = Random(1))
        Categories.all.forEach { category ->
            for (level in Absurdity.MIN..Absurdity.MAX) {
                val excuse = generator.generate(ExcuseRequest(category.id, Tone.CASUAL, level))
                assertEquals(category.id, excuse.categoryId)
                assertEquals(level, excuse.absurdity)
                assertTrue(
                    "Excuse for ${category.id}/$level should contain one of its cores: ${excuse.text}",
                    coreTexts(category.id, level).any { excuse.text.contains(it) || excuse.text.contains(ExcuseGenerator.lowercaseFirst(it)) },
                )
            }
        }
    }

    @Test
    fun absurdityChangesTheContent() {
        val generator = ExcuseGenerator(random = Random(7))
        val low = generator.generate(ExcuseRequest("late_class", Tone.CASUAL, 1)).text
        val high = generator.generate(ExcuseRequest("late_class", Tone.CASUAL, 5)).text
        assertTrue(coreTexts("late_class", 1).any { low.contains(it) || low.contains(ExcuseGenerator.lowercaseFirst(it)) })
        assertTrue(coreTexts("late_class", 5).any { high.contains(it) || high.contains(ExcuseGenerator.lowercaseFirst(it)) })
        assertTrue(coreTexts("late_class", 1).none { high.contains(it) })
    }

    @Test
    fun toneSelectsMatchingFrame() {
        Tone.entries.forEach { tone ->
            val generator = ExcuseGenerator(random = Random(3))
            val text = generator.generate(ExcuseRequest("meeting", tone, 2)).text
            val openings = catalog.framesFor(tone).map { it.pattern.substringBefore("{").trim() }
            assertTrue("$tone excuse should open with a $tone frame: $text", openings.any { text.startsWith(it) })
        }
    }

    @Test
    fun ridiculousToneAddsGarnish() {
        val generator = ExcuseGenerator(random = Random(11))
        repeat(20) {
            val text = generator.generate(ExcuseRequest("task", Tone.RIDICULOUS, 3)).text
            assertTrue("Ridiculous excuse should include a garnish: $text", catalog.garnishes.any { text.contains(it) })
        }
    }

    @Test
    fun sameSeedProducesSameExcuse() {
        val request = ExcuseRequest("birthday", Tone.DRAMATIC, 4)
        val first = ExcuseGenerator(random = Random(42)).generate(request)
        val second = ExcuseGenerator(random = Random(42)).generate(request)
        assertEquals(first, second)
    }

    @Test
    fun neverRepeatsPreviousExcuseWhenAlternativesExist() {
        val generator = ExcuseGenerator(random = Random(5))
        val request = ExcuseRequest("homework", Tone.PROFESSIONAL, 3)
        var previous = generator.generate(request).text
        repeat(200) {
            val next = generator.generate(request, previousText = previous).text
            assertNotEquals(previous, next)
            previous = next
        }
    }

    @Test
    fun avoidsDuplicateEvenWithRandomStuckOnSameValue() {
        // A random source that always returns 0 would pick the same combination forever.
        val stuck = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
        }
        val generator = ExcuseGenerator(random = stuck)
        val request = ExcuseRequest("message", Tone.CASUAL, 2)
        val first = generator.generate(request).text
        val second = generator.generate(request, previousText = first).text
        assertNotEquals(first, second)
    }

    @Test
    fun returnsTheOnlyOptionWhenNoAlternativeExists() {
        val tiny = TemplateCatalog(
            cores = listOf(CoreTemplate("x", 1, "Only excuse.")),
            frames = listOf(ToneFrame(Tone.CASUAL, "{core}")),
            garnishes = emptyList(),
            escalations = emptyList(),
        )
        val generator = ExcuseGenerator(tiny, Random(0))
        val result = generator.generate(ExcuseRequest("x", Tone.CASUAL, 1), previousText = "Only excuse.")
        assertEquals("Only excuse.", result.text)
    }

    @Test
    fun makeItWorseRaisesAbsurdityByOne() {
        val generator = ExcuseGenerator(random = Random(9))
        val start = generator.generate(ExcuseRequest("late_work", Tone.CASUAL, 2))
        val worse = generator.makeItWorse(start)
        assertEquals(3, worse.absurdity)
        assertEquals(start.categoryId, worse.categoryId)
        assertEquals(start.tone, worse.tone)
        assertNotEquals(start.text, worse.text)
    }

    @Test
    fun makeItWorseAtMaximumAppendsEscalation() {
        val generator = ExcuseGenerator(random = Random(13))
        val max = GeneratedExcuse("Something happened.", "emergency", Tone.DRAMATIC, Absurdity.MAX)
        val worse = generator.makeItWorse(max)
        assertEquals(Absurdity.MAX, worse.absurdity)
        assertTrue(catalog.escalations.any { worse.text.endsWith(it) })
    }

    @Test
    fun unknownCategoryFallsBackToGeneralExcuses() {
        val generator = ExcuseGenerator(random = Random(2))
        val excuse = generator.generate(ExcuseRequest("does_not_exist", Tone.CASUAL, 1))
        assertTrue(coreTexts(Categories.GENERAL, 1).any { excuse.text.contains(it) || excuse.text.contains(ExcuseGenerator.lowercaseFirst(it)) })
    }

    @Test
    fun outOfRangeAbsurdityIsClamped() {
        val generator = ExcuseGenerator(random = Random(4))
        assertEquals(Absurdity.MAX, generator.generate(ExcuseRequest("task", Tone.CASUAL, 99)).absurdity)
        assertEquals(Absurdity.MIN, generator.generate(ExcuseRequest("task", Tone.CASUAL, -3)).absurdity)
    }

    @Test
    fun catalogsCanBeExtendedWithoutChangingTheEngine() {
        val extra = TemplateCatalog(
            cores = listOf(CoreTemplate("gym", 1, "My gym bag was emotionally unavailable.")),
            frames = emptyList(),
            garnishes = emptyList(),
            escalations = emptyList(),
        )
        val generator = ExcuseGenerator(catalog + extra, Random(0))
        val excuse = generator.generate(ExcuseRequest("gym", Tone.CASUAL, 1))
        assertTrue(excuse.text.contains("gym bag was emotionally unavailable"))
    }

    @Test
    fun lowercaseFirstKeepsPronounI() {
        assertEquals("I forgot.", ExcuseGenerator.lowercaseFirst("I forgot."))
        assertEquals("I'm late.", ExcuseGenerator.lowercaseFirst("I'm late."))
        assertEquals("my bus left.", ExcuseGenerator.lowercaseFirst("My bus left."))
    }

    @Test
    fun outputHasNoUnfilledPlaceholders() {
        val generator = ExcuseGenerator(random = Random(21))
        Categories.all.forEach { category ->
            Tone.entries.forEach { tone ->
                val text = generator.generate(ExcuseRequest(category.id, tone, 3)).text
                assertTrue("Placeholder left in: $text", '{' !in text && '}' !in text)
            }
        }
    }
}
