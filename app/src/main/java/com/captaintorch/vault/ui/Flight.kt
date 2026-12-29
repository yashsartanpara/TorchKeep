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
    /** The small picture of the card on a compact row. The card flies to it and the row itself never leaves.
     *  Observable: a row that has just moved (pinned from its details) is drawn before its picture is placed. */
    internal val thumbs = mutableStateMapOf<String, Rect>()
    /** How far the open details page is from the list (0 on the list, 1 open), and its card's size. Read while drawing. */
    internal var progress: State<Float>? by mutableStateOf(null)
    internal var page = Size.Zero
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
    // A moved row's old copy can go after the new one is placed: it only takes back its own place.
    val own = remember(id) { arrayOfNulls<Rect>(1) }
    DisposableEffect(id) { onDispose { if (flight.spots[id] === own[0]) flight.spots.remove(id) } }
    return onGloballyPositioned { own[0] = Rect(it.positionInRoot(), it.size.toSize()).also { at -> flight.spots[id] = at } }
        .graphicsLayer {
            alpha = when {
                flight.id != id || !flight.ready || id in flight.thumbs -> 1f
                // A slim row looks different from the card landing on it, so it is back before the card lets go.
                flight.spots[id]?.let { slimOrigin(it.size, flight.page) } == true -> landedAlpha(flight.progress?.value ?: 1f)
                else -> 0f
            }
        }
}

/** Marks the small card picture on a compact row as the place the details card grows out of. */
@Composable
internal fun Modifier.flightThumb(id: String): Modifier {
    val flight = LocalCardFlight.current
    // A moved row's old copy can go after the new one is placed: it only takes back its own place.
    val own = remember(id) { arrayOfNulls<Rect>(1) }
    DisposableEffect(id) { onDispose { if (flight.thumbs[id] === own[0]) flight.thumbs.remove(id) } }
    return onGloballyPositioned { own[0] = Rect(it.positionInRoot(), it.size.toSize()).also { at -> flight.thumbs[id] = at } }
        .graphicsLayer { alpha = if (flight.id == id && flight.ready) landedAlpha(flight.progress?.value ?: 1f) else 1f }
}

/** Too flat for the card to shrink into without looking squashed. */
internal fun slimOrigin(from: Size, page: Size): Boolean =
    !from.isEmpty() && !page.isEmpty() && (from.height / page.height) / (from.width / page.width) !in .72f..1.4f

/** The last stretch of the way home, where the flying card hands over to what the list shows. */
private const val HANDOVER = .05f

/** What waits on the list: solid by the time [flyingAlpha] starts to drop, so there is never a gap. */
internal fun landedAlpha(p: Float) = ((2 * HANDOVER - p) / HANDOVER).coerceIn(0f, 1f)

internal fun flyingAlpha(p: Float) = (p / HANDOVER).coerceIn(0f, 1f)

@Composable
internal fun Modifier.flightTarget(id: String): Modifier {
    val reveal = LocalPageReveal.current ?: return this
    val flight = LocalCardFlight.current
    var own by remember { mutableStateOf<Rect?>(null) }
    DisposableEffect(id, reveal) {
        flight.progress = reveal.hero
        onDispose { flight.ready = false; if (flight.progress === reveal.hero) flight.progress = null }
    }
    return zIndex(1f).onGloballyPositioned {
        own = Rect(it.positionInRoot(), it.size.toSize())
        flight.page = it.size.toSize()
        flight.ready = true
    }.graphicsLayer {
        val p = reveal.hero.value
        if (p == 1f) return@graphicsLayer
        val to = own
        if (to == null || to.isEmpty) { alpha = 0f; return@graphicsLayer }
        val thumb = flight.thumbs[id]
        val from = thumb ?: flight.spots[id]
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
        if (!slimOrigin(from.size, to.size)) {
            scaleY = 1f + (h - 1f) * q
            if (thumb != null) alpha = flyingAlpha(p)
        }
        else {
            // Opening from a slim row: uncover the card instead of squashing it.
            scaleY = scaleX
            clip = true
            shape = TopSlice((1f + (h / w - 1f) * q).coerceIn(.05f, 1f))
            alpha = flyingAlpha(p)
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
