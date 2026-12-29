package com.captaintorch.vault.ui

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightTest {
    private val page = Size(995f, 627f)

    @Test fun `card shrinks into its picture and into a full card but not into a flat row`() {
        assertFalse(slimOrigin(Size(147f, 95f), page))
        assertFalse(slimOrigin(Size(995f, 627f), page))
        assertTrue(slimOrigin(Size(995f, 180f), page))
        assertFalse(slimOrigin(Size.Zero, page))
    }

    @Test fun `something solid is always there while the card lands`() {
        for (i in 0..100) assertTrue("at $i", maxOf(landedAlpha(i / 100f), flyingAlpha(i / 100f)) == 1f)
        assertEquals(1f, landedAlpha(0f)); assertEquals(0f, flyingAlpha(0f))
        assertEquals(0f, landedAlpha(1f)); assertEquals(1f, flyingAlpha(1f))
    }
}
