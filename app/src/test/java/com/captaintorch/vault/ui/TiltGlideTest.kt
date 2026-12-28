package com.captaintorch.vault.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class TiltGlideTest {
    /** A 60 Hz screen and a sensor that reports only every 4th frame, as on a slow phone. */
    @Test fun movesEveryFrameWithoutJumpsBetweenSensorReports() {
        val glide = TiltGlide()
        val steps = (0 until 240).map { frame ->
            if (frame % 4 == 0) glide.target = .4f * sin(2 * PI * frame / 60.0 * .5).toFloat()
            val before = glide.value
            glide.step(1 / 60f)
            glide.value - before
        }.drop(30)
        val change = steps.zipWithNext { a, b -> abs(b - a) }.max()
        assertTrue("speed changed by $change of a card width between frames", change < .004f)
    }

    @Test fun reachesTheTargetWithoutOvershootingAndSettles() {
        val glide = TiltGlide().apply { target = .5f }
        assertTrue(glide.shouldStart)
        repeat(90) { glide.step(1 / 60f); assertTrue(glide.value <= .5f) }
        assertTrue(glide.settled)
        assertEquals(.5f, glide.value, .002f)
    }

    @Test fun samePathAtAnyRefreshRate() {
        val slow = TiltGlide().apply { target = 1f }
        val fast = TiltGlide().apply { target = 1f }
        repeat(12) { slow.step(1 / 60f) }
        repeat(24) { fast.step(1 / 120f) }
        assertEquals(slow.value, fast.value, .0001f)
    }

    @Test fun ignoresSensorNoiseAtRest() {
        assertTrue(!TiltGlide().apply { target = .008f }.shouldStart)
    }
}
