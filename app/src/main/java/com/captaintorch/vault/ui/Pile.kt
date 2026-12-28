package com.captaintorch.vault.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.floor

/** Thin card edges above the bands: enough to say that there are more cards. */
internal const val PILE_EDGES = 3

/**
 * Shape of the pile. The front card has [bands] cards above it that show their top [band], and behind those
 * a few thin [edge]s however many cards have gone by.
 */
internal class PileShape(val band: Float, val edge: Float, val bands: Int) {
    val depth get() = bands + PILE_EDGES
    /** How much of the pile shows above a card with [over] cards on top of it. */
    private fun rise(over: Float) = band * over.coerceIn(0f, bands.toFloat()) + edge * (over - bands).coerceIn(0f, PILE_EDGES.toFloat())
    /** Top of card [card] when [front] cards have gone by (fractions are a card on its way). */
    fun top(card: Int, front: Float) = (rise(front) - rise(front - card)).coerceAtLeast(0f)
}

/** Named bands that fit while two whole cards and half of the third stay in view. */
internal fun bandsFor(room: Float, card: Float, band: Float): Int = ((room - card * 2.5f) / band).toInt().coerceIn(1, 3)

/**
 * Full-card lists in 2.0: a card scrolled to the top stops there and the next one slides over it, so the cards
 * gone by stay as a pile. The latest ones show their top band as in the Stacked view. Everything follows the scroll position, read while drawing.
 */
internal class CardPile(private val list: LazyListState) {
    var on by mutableStateOf(false)
    /** 1 = piled up, 0 = every card in its own place (while one is being moved). */
    var hold by mutableFloatStateOf(1f)
    var form = PileShape(0f, 0f, 1)
    /** Space between two cards of the list. */
    var gap = 0f
    private var order: Map<Any, Int> = emptyMap()
    private var resting = -1f

    fun cards(keys: List<String>) { order = keys.withIndex().associate { (i, k) -> k to i } }

    private fun info(key: Any): LazyListItemInfo? = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
    private fun slot(card: Int, front: Float) = form.top(card, front)
    private fun line(card: Int) = slot(card, card.toFloat())

    /** Number of the front card, plus how far the next one has slid over it. -1 = no pile yet. */
    fun front(): Float {
        var last = -1
        for (item in list.layoutInfo.visibleItemsInfo) {
            val i = order[item.key] ?: continue
            val left = item.offset - line(i)
            if (left <= 0f) { last = i; continue }
            if (i == 0) return keep(-1f)
            val way = item.size + gap - (line(i) - line(i - 1))
            return keep(i - 1 + (1f - left / way.coerceAtLeast(1f)).coerceIn(0f, 1f))
        }
        // Only section titles on screen: the pile stays as it was.
        return if (last >= 0) keep(last.toFloat()) else resting.coerceAtMost(order.size - 1f)
    }

    private fun keep(value: Float): Float { resting = value; return value }

    /** How far the pile moves a card from its place in the list. */
    fun shift(key: String): Float {
        val i = order[key] ?: return 0f
        val item = info(key) ?: return 0f
        val f = front()
        return if (!on || f < i) 0f else (slot(i, f) - item.offset) * hold
    }

    /** The next card covers most of this one, so only its band counts. */
    fun under(key: String): Boolean { val i = order[key] ?: return false; return on && front() - i > .6f }

    /** Card whose band is at [y]; null over the front card and below. */
    fun bandAt(y: Float): String? {
        val f = front()
        val top = floor(f).toInt()
        if (!on || top < 1 || y < 0f || y >= slot(top, f)) return null
        // The thin edges are too small to aim at: they bring back the nearest card without a band.
        val i = (top - 1 downTo (top - form.bands - 1).coerceAtLeast(0)).firstOrNull { y >= slot(it, f) }
            ?: (top - form.bands - 1).coerceAtLeast(0)
        return order.entries.firstOrNull { it.value == i }?.key as? String
    }

    /** Scroll offset at which this card is the front one, shown in full. */
    fun restOffset(key: String): Int = -line(order[key] ?: 0).toInt()

    /** [inList] cards start from their place in the list, the others from the top of it. */
    fun GraphicsLayerScope.settle(key: String, inList: Boolean) {
        val item = info(key)
        if (!inList && (!on || item != null)) { alpha = 0f; return }
        if (!on) return
        val i = order[key] ?: return
        val f = front()
        if (f < i || inList && item == null) return
        val depth = f - i
        val y = slot(i, f)
        translationY = if (item == null) y else (y - item.offset) * hold
        // Stays solid until a newer card hides it completely.
        alpha = if (depth >= form.depth + 1) 0f else if (item == null) hold else 1f
        if (hold < 1f) return
        // Edges get narrower towards the back.
        transformOrigin = TransformOrigin(.5f, 0f)
        scaleX = 1f - .03f * (depth - form.bands).coerceIn(0f, PILE_EDGES.toFloat())
        scaleY = scaleX
        // A taller card must not show below the one lying on it.
        val coverIndex = maxOf(i + 1, floor(f).toInt())
        val cover = list.layoutInfo.visibleItemsInfo.firstOrNull { order[it.key] == coverIndex } ?: return
        val top = if (f >= coverIndex) slot(coverIndex, f) else cover.offset.toFloat()
        clip = true
        shape = Above((top + cover.size - y) / scaleY)
    }

    /** Two cards of one bank look alike, so a card lying on another gets a light rim. */
    fun ContentDrawScope.edges(key: String, radius: Dp) {
        drawContent()
        if (!on) return
        val i = order[key] ?: return
        val f = front()
        val corner = CornerRadius(radius.toPx())
        val over = if (i == 0) 0f else ((f - i + 1f) * 6f).coerceIn(0f, 1f)
        if (over > 0f) drawRoundRect(
            Brush.verticalGradient(listOf(Color.White.copy(.5f * over), Color.Transparent), endY = 40.dp.toPx()),
            cornerRadius = corner, style = Stroke(1.5.dp.toPx()),
        )
    }

    /** Text under a card goes as soon as the next card comes over it. */
    fun GraphicsLayerScope.fadeNote(key: String) {
        val i = order[key] ?: return
        if (on) alpha = 1f - ((front() - i) * 5f).coerceIn(0f, 1f)
    }

    /** Section titles fade while they pass over the pile, and stop taking taps there. */
    fun GraphicsLayerScope.fadeTitle(key: String) {
        val title = info(key) ?: return
        val f = front()
        if (!on || f < 0f) return
        val i = floor(f).toInt()
        val card = list.layoutInfo.visibleItemsInfo.firstOrNull { order[it.key] == i }
        if (card != null && card.index > title.index) {
            // Its section has reached the pile. Above the very first card there is no pile to cross.
            if (i > 0) { alpha = 0f; translationY = -10_000f }
            return
        }
        val bottom = if (card == null) Float.MAX_VALUE else slot(i, f) + card.size
        alpha = (1f - (bottom - title.offset) / title.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        if (alpha == 0f) translationY = -10_000f
    }

    private class Above(private val bottom: Float) : Shape {
        // Wider than the card, so its shadow isn't cut at the sides.
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
            Outline.Rectangle(Rect(-size.width, -size.height, size.width * 2, bottom.coerceAtLeast(0f)))
    }
}

/** [card] is the usual height of a card with its space. [moving]: a card is being dragged, so all of them go back to their own places. */
@Composable
internal fun CardPile.Refresh(keys: List<String>, active: Boolean, band: Dp, card: Dp, space: Dp, moving: Boolean = false) {
    val density = LocalDensity.current
    gap = with(density) { space.toPx() }
    // The top bar and the dock take about 220 dp of the screen, the edges 18.
    val room = LocalConfiguration.current.screenHeightDp - 238f
    form = with(density) { PileShape(band.toPx(), 6.dp.toPx(), bandsFor(room, card.value, band.value)) }
    cards(keys)
    val held by animateFloatAsState(if (moving) 0f else 1f, Motion.std(220), label = "pile")
    val now = held
    SideEffect { on = active; hold = now }
}

@Composable
internal fun CardPile.isUnder(key: String): Boolean {
    val value by remember(this, key) { derivedStateOf { under(key) } }
    return value
}

internal fun Modifier.piled(pile: CardPile, key: String) = graphicsLayer { with(pile) { settle(key, inList = true) } }
/** For the card itself, inside [piled]. */
internal fun Modifier.pileEdges(pile: CardPile, key: String, radius: Dp) = drawWithContent { with(pile) { edges(key, radius) } }
internal fun Modifier.pileNote(pile: CardPile, key: String) = graphicsLayer { with(pile) { fadeNote(key) } }
internal fun Modifier.pileTitle(pile: CardPile, key: String) = graphicsLayer { with(pile) { fadeTitle(key) } }

/** The cards the list has already let go of. Goes behind the list, which draws the ones it still holds. */
@Composable
internal fun BoxScope.PileBehind(pile: CardPile, keys: List<String>, top: Dp, face: @Composable (Int) -> Unit) {
    if (!pile.on) return
    val front by remember(pile, keys) { derivedStateOf { floor(pile.front()).toInt() } }
    Box(Modifier.matchParentSize().clipToBounds().clearAndSetSemantics { }) {
        for (i in (front - pile.form.depth - 1).coerceAtLeast(0)..front.coerceAtMost(keys.lastIndex)) key(keys[i]) {
            Box(Modifier.padding(start = 16.dp, end = 16.dp, top = top).fillMaxWidth()
                .graphicsLayer { with(pile) { settle(keys[i], inList = false) } }) { face(i) }
        }
    }
}
