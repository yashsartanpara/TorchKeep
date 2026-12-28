package com.captaintorch.vault.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SwipeCardTest {
    @Test fun scrollOnlyEnoughToClearTheDockOrTopEdge() {
        assertEquals(70f, trayScroll(470f, 200f, 600f))
        assertEquals(-45f, trayScroll(-45f, 200f, 600f))
        assertEquals(0f, trayScroll(100f, 200f, 600f))
    }

    @Test fun shortDragsReturnToRest() {
        for (distance in listOf(-.5f, 0f, .5f)) assertNull(trayAt(distance))
    }

    @Test fun directionSelectsOnlyTheTray() {
        for (distance in listOf(.52f, .9f, 1f)) {
            assertEquals(Tray.QUICK, trayAt(-distance))
            assertEquals(Tray.MANAGE, trayAt(distance))
        }
    }

    @Test fun dragScrollKeepsOneSpeedAtAnyRefreshRate() {
        fun second(hz: Int) = (1..hz).sumOf { frameShare(1_000_000_000L / hz).toDouble() }
        for (hz in listOf(60, 90, 120)) assertEquals(60.0, second(hz), .01)
        assertEquals(2f, frameShare(500_000_000L))
    }
}
