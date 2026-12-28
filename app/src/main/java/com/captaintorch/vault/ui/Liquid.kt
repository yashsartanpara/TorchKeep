package com.captaintorch.vault.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.Shadow

internal val LocalGlassSource = compositionLocalOf<Backdrop?> { null }

@Composable
internal fun GlassScene(content: @Composable () -> Unit) {
    val source = rememberLayerBackdrop()
    Box(Modifier.fillMaxSize()) {
        // Record the decorative surface separately so panels can't recursively sample themselves.
        Box(Modifier.matchParentSize().pageReveal(rise = false).layerBackdrop(source).aurora().grain())
        CompositionLocalProvider(LocalGlassSource provides source, content = content)
    }
}

@Composable
internal fun Modifier.glass(
    shape: Shape = CircleShape,
    source: Backdrop? = LocalGlassSource.current,
    clear: Boolean = false,
    selected: Boolean = false,
    /** Takes the colour out of what shows through, so bright cards don't tint the controls above them. */
    mute: Boolean = false,
): Modifier {
    if (source == null || Build.VERSION.SDK_INT < 31) {
        return if (selected) background(MaterialTheme.colorScheme.primary, shape) else frosted(shape)
    }
    val dark = LocalVaultExtras.current.dark
    val fill = if (dark xor selected) Color.Black else Color.White
    val opacity = when {
        selected -> .72f
        clear -> .21f
        mute -> if (dark) .5f else .66f
        dark -> .42f
        else -> .52f
    }
    return drawBackdrop(
        backdrop = source, shape = { shape },
        effects = {
            if (mute) colorControls(saturation = .12f)
            blur(if (clear) 1.5.dp.toPx() else 6.dp.toPx())
            lens(12.dp.toPx(), 22.dp.toPx(), depthEffect = true)
        },
        highlight = { Highlight(width = 1.4.dp, style = HighlightStyle.Default(
            color = Color.White.copy(.85f), angle = 52f, falloff = 1.6f,
        )) },
        shadow = { Shadow(radius = 12.dp, color = Color.Black.copy(if (dark) .32f else .14f)) },
        onDrawSurface = {
            drawRect(fill.copy(opacity))
            drawRect(Brush.verticalGradient(listOf(
                Color.White.copy(.22f), Color.Transparent, Color.White.copy(.055f),
            )))
        },
    )
}

// A fine dot grid that fades in from two corners. It gives the glass something to bend; the middle stays plain.
@Composable
private fun Modifier.grain(): Modifier {
    val dark = LocalVaultExtras.current.dark
    return drawWithCache {
        val ink = if (dark) Color.White else Color.Black
        val rows = (size.height / 15.dp.toPx()).toInt()
        val columns = (size.width / 15.dp.toPx()).toInt()
        val step = 15.dp.toPx()
        val dot = 1.7.dp.toPx()
        fun patch(x: Float, y: Float, radius: Float, strength: Float): Pair<List<Offset>, Brush> {
            val centre = Offset(size.width * x, size.height * y)
            val points = buildList {
                for (row in 0..rows) for (col in 0..columns) {
                    val at = Offset((col + .5f) * step, (row + .5f) * step)
                    if ((at - centre).getDistance() < radius) add(at)
                }
            }
            return points to Brush.radialGradient(listOf(ink.copy(strength), ink.copy(strength * .45f), Color.Transparent), centre, radius)
        }
        val patches = listOf(
            patch(1f, .02f, size.width * .85f, if (dark) .26f else .22f),
            patch(.5f, 1.02f, size.width * .95f, if (dark) .3f else .26f),
        )
        onDrawBehind {
            patches.forEach { (points, brush) -> drawPoints(points, PointMode.Points, brush, dot, StrokeCap.Round) }
        }
    }
}
