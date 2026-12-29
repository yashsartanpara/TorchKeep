package com.captaintorch.vault.ui

import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
    val strength = glassStrength()
    if (strength == GlassStrength.SOLID) {
        return if (selected) background(MaterialTheme.colorScheme.primary, shape) else frosted(shape, opaque = true)
    }
    if (source == null || Build.VERSION.SDK_INT < 31) {
        return if (selected) background(MaterialTheme.colorScheme.primary, shape) else frosted(shape)
    }
    val dark = LocalVaultExtras.current.dark
    val fill = if (dark xor selected) Color.Black else Color.White
    val see = strength == GlassStrength.CLEAR
    // A large phone font gets a more solid pane behind its text
    val boost = if (LocalConfiguration.current.fontScale >= 1.3f) .1f else 0f
    val opacity = when {
        selected -> .72f
        clear -> .21f
        // Clear: a light tint and almost no blur, so shapes show through. Frosted: a heavier tint and blur.
        mute -> (if (dark) .5f else .66f) - (if (see) .24f else 0f) + boost
        dark -> (if (see) .16f else .46f) + boost
        else -> (if (see) .24f else .58f) + boost
    }
    return drawBackdrop(
        backdrop = source, shape = { shape },
        effects = {
            if (mute) colorControls(saturation = .12f)
            blur(if (clear) 1.5.dp.toPx() else if (see) 1.dp.toPx() else 10.dp.toPx())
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

/**
 * The glass strength actually drawn: the one picked in Appearance, made Solid while the phone's
 * High contrast text is on (Android 16+), and never Clear with a large phone font.
 */
@Composable
internal fun glassStrength(): GlassStrength {
    val chosen = LocalAppearance.current.glassStrength
    if (highContrastText()) return GlassStrength.SOLID
    if (chosen == GlassStrength.CLEAR && LocalConfiguration.current.fontScale >= 1.3f) return GlassStrength.FROSTED
    return chosen
}

/** The phone's High contrast text setting, kept up to date while the app is open. Android 16 made it public. */
@Composable
internal fun highContrastText(): Boolean {
    if (Build.VERSION.SDK_INT < 36) return false
    val ctx = LocalContext.current
    val am = remember(ctx) { ctx.getSystemService(AccessibilityManager::class.java) }
    var on by remember(am) { mutableStateOf(runCatching { am?.isHighContrastTextEnabled == true }.getOrDefault(false)) }
    DisposableEffect(am) {
        val listener = AccessibilityManager.HighContrastTextStateChangeListener { on = it }
        val added = runCatching { am?.addHighContrastTextStateChangeListener(ContextCompat.getMainExecutor(ctx), listener) }.isSuccess
        onDispose { if (added) runCatching { am?.removeHighContrastTextStateChangeListener(listener) } }
    }
    return on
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
