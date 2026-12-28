package com.captaintorch.vault.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolishTest {
    private val all = listOf("a", "b", "c", "d")

    @Test fun undoReturnsCardsToTheirPlaces() {
        for (gone in listOf(setOf("a"), setOf("d"), setOf("b", "c"), setOf("a", "d"), all.toSet())) {
            val removed = all.withIndex().filter { it.value in gone }
            assertEquals(all, (all - gone).putBack(removed) { it })
        }
    }

    @Test fun undoNeverDuplicatesACard() {
        assertEquals(all, all.putBack(listOf(IndexedValue(1, "b"))) { it })
        assertEquals(listOf("d"), emptyList<String>().putBack(listOf(IndexedValue(3, "d"))) { it })
    }

    @Test fun amountTakesOnlyMoney() {
        assertEquals("1250.50", amountInput("1250.5", "1250.50"))
        assertEquals("1250.50", amountInput("1250.50", "1250.505"))
        assertEquals("12", amountInput("12", "1.2.3"))
        assertEquals("4500", amountInput("", "\u20b94,500"))
        assertEquals("1234567", amountInput("1234567", "12345678"))
        assertEquals("", amountInput("5", ""))
    }

    @Test fun metalFinishIsForPremiumCardsOnly() {
        for (name in listOf("Burgundy Private", "Infinia", "Magnus", "Regalia Reserve")) assertTrue(name, isPremiumCard(name))
        for (name in listOf("Millennia", "Coral", "SimplyCLICK", "")) assertFalse(name, isPremiumCard(name))
    }

    @Test fun tabHighlightStretchesAndStaysInsideTheDock() {
        assertEquals(0f to 1f, lensSpan(0f, 0f))
        assertEquals(1f to 1f, lensSpan(1f, 1f))
        assertEquals(0f to 2f, lensSpan(0f, 1f)) // front edge there, back edge still home
        for (l in -3..13) for (r in -3..13) {
            val (x, wide) = lensSpan(l / 10f, r / 10f)
            assertTrue(wide >= .86f && x >= -.03f && x + wide <= 2.03f)
        }
        assertEquals(0f, lensPull(0f)); assertEquals(0f, lensPull(1f)); assertEquals(0f, lensPull(-1f))
        assertTrue(lensPull(.5f) > .9f && lensPull(-.5f) < -.9f)
    }

    @Test fun passedCardsPileUpInBandsThenEdges() {
        val pile = PileShape(band = 58f, edge = 6f, bands = 2)
        // The first cards settle one band below each other.
        assertEquals(listOf(0f, 58f, 116f), listOf(0, 1, 2).map { pile.top(it, 2f) })
        // With many cards gone by: hidden ones at the very top, three edges, two bands, the front card.
        assertEquals(listOf(0f, 0f, 6f, 12f, 18f, 76f, 134f), (13..19).map { pile.top(it, 19f) })
        // The pile never grows past that, and moves without a jump.
        for (step in 0..400) assertTrue(pile.top((step / 20), step / 20f) <= 134f)
        for (step in 100..400) assertEquals(pile.top(5, step / 20f), pile.top(5, (step + 1) / 20f), 6f)
    }

    @Test fun twoWholeCardsStayInViewBelowThePile() {
        for (height in listOf(640, 720, 800, 914, 1000)) for (card in listOf(180f, 235f)) {
            val bands = bandsFor(height - 238f, card, 58f)
            assertTrue(bands in 1..3)
            if (bands > 1) assertTrue(height - 238f - bands * 58f >= card * 2)
        }
        assertEquals(2, bandsFor(914 - 238f, 219f, 58f))
        assertEquals(1, bandsFor(740 - 238f, 219f, 58f))
    }

    @Test fun onlyCardsNewToTheListPlayTheArrival() {
        assertEquals(listOf("c"), newKeys(setOf("a", "b"), listOf("a", "c", "b"), settled = true))
        assertEquals(listOf("a", "b"), newKeys(emptySet(), listOf("a", "b"), settled = true))
        // The app's own opening animation is still running, or the list is shown for the first time.
        assertEquals(emptyList<String>(), newKeys(emptySet(), listOf("a"), settled = false))
        assertEquals(emptyList<String>(), newKeys(null, listOf("a"), settled = true))
    }
}
