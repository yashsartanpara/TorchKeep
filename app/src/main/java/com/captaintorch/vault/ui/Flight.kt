package com.captaintorch.vault.ui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex

/** Where each card on the home list sits, so its details page can grow out of it and settle back into it. */
internal class CardFlight {
    /** Positions only, never card data. Read while drawing, so it needn't be observable. */
    internal val spots = HashMap<String, Rect>()
    /** Card whose details are open or moving: the list leaves its place empty. */
    var id by mutableStateOf<String?>(null)
    /** The details page has been laid out, so the list can let go of the card without a gap. */
    var ready by mutableStateOf(false)
}

internal val LocalCardFlight = staticCompositionLocalOf { CardFlight() }

/** Progress of a details page opening over the list: [hero] moves the card, [rest] fades in everything else. */
internal class PageReveal(val hero: State<Float>, val rest: State<Float>)

internal val LocalPageReveal = compositionLocalOf<PageReveal?> { null }

@Composable
internal fun Modifier.flightOrigin(id: String): Modifier {
    val flight = LocalCardFlight.current
    DisposableEffect(id) { onDispose { flight.spots.remove(id) } }
    return onGloballyPositioned { flight.spots[id] = Rect(it.positionInRoot(), it.size.toSize()) }
        .graphicsLayer { alpha = if (flight.id == id && flight.ready) 0f else 1f }
}

@Composable
internal fun Modifier.flightTarget(id: String): Modifier {
    val reveal = LocalPageReveal.current ?: return this
    val flight = LocalCardFlight.current
    var own by remember { mutableStateOf<Rect?>(null) }
    DisposableEffect(id) { onDispose { flight.ready = false } }
    return zIndex(1f).onGloballyPositioned {
        own = Rect(it.positionInRoot(), it.size.toSize())
        flight.ready = true
    }.graphicsLayer {
        val p = reveal.hero.value
        if (p == 1f) return@graphicsLayer
        val to = own
        if (to == null || to.isEmpty) { alpha = 0f; return@graphicsLayer }
        val from = flight.spots[id]
        if (from == null || from.isEmpty) {
            // Deleted, filtered out or scrolled away: there is no place to return to.
            alpha = reveal.rest.value
            scaleX = .94f + .06f * p.coerceIn(0f, 1f)
            scaleY = scaleX
            return@graphicsLayer
        }
        val q = 1f - p
        val w = from.width / to.width
        val h = from.height / to.height
        transformOrigin = TransformOrigin(0f, 0f)
        translationX = (from.left - to.left) * q
        translationY = (from.top - to.top) * q
        scaleX = 1f + (w - 1f) * q
        if (h / w in .72f..1.4f) scaleY = 1f + (h - 1f) * q
        else {
            // Opening from a slim row: uncover the card instead of squashing it.
            scaleY = scaleX
            clip = true
            shape = TopSlice((1f + (h / w - 1f) * q).coerceIn(.05f, 1f))
            alpha = (p * 5f).coerceIn(0f, 1f)
        }
    }
}

private class TopSlice(private val part: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { 22.dp.toPx() }
        return Outline.Rounded(RoundRect(size.copy(height = size.height * part).toRect(), CornerRadius(r)))
    }
}

/** Everything on a details page except its card. */
@Composable
internal fun Modifier.pageReveal(rise: Boolean = true): Modifier {
    val reveal = LocalPageReveal.current ?: return this
    return graphicsLayer {
        val p = reveal.rest.value
        alpha = p.coerceIn(0f, 1f)
        if (rise) translationY = (1f - p) * 26.dp.toPx()
    }
}
