package com.captaintorch.vault.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Lock screen of TorchKeep 2.0: an unlit torch that catches light as the vault opens. */
@Composable
internal fun GlassLock(opening: Boolean, onUnlock: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val fade by animateFloatAsState(if (opening) 0f else 1f, Motion.std(160), label = "Lock text")
    GlassScene {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Torch(opening, Modifier.size(210.dp))
            Column(Modifier.graphicsLayer { alpha = fade }, horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(18.dp))
                Text("TorchKeep", style = MaterialTheme.typography.headlineLarge, color = cs.onBackground)
                Spacer(Modifier.height(8.dp))
                Text("Your cards are locked.\nOnly you can open them.", style = MaterialTheme.typography.bodyLarge,
                    color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.weight(1.25f))
            Column(Modifier.graphicsLayer { alpha = fade; translationY = (1f - fade) * 20.dp.toPx() },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.widthIn(max = 380.dp).fillMaxWidth().heightIn(min = 60.dp).pressable(label = "Unlock") { if (!opening) onUnlock() }
                    .glass(selected = true).padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Fingerprint, null, Modifier.size(24.dp), cs.onPrimary)
                    Spacer(Modifier.width(10.dp))
                    Text("Unlock", style = MaterialTheme.typography.titleMedium, color = cs.onPrimary)
                }
            }
        }
    }
}

@Composable
internal fun Torch(lit: Boolean, modifier: Modifier, ink: Color = MaterialTheme.colorScheme.onBackground, dark: Boolean = LocalVaultExtras.current.dark) {
    val light by animateFloatAsState(if (lit) 1f else 0f, tween(220, easing = Motion.out), label = "Torch")
    val flare by animateFloatAsState(if (lit) 1f else 0f, tween(420, easing = Motion.out), label = "Flare")
    val ember by rememberInfiniteTransition(label = "Ember").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Ember")
    val outer = remember {
        Path().apply {
            moveTo(52f, 2f)
            cubicTo(56f, 28f, 88f, 42f, 88f, 77f)
            cubicTo(88f, 101f, 71f, 117f, 50f, 117f)
            cubicTo(29f, 117f, 12f, 101f, 12f, 77f)
            cubicTo(12f, 58f, 24f, 48f, 29f, 32f)
            cubicTo(32f, 43f, 36f, 49f, 43f, 52f)
            cubicTo(38f, 34f, 42f, 15f, 52f, 2f)
            close()
        }
    }
    val inner = remember {
        Path().apply {
            moveTo(51f, 60f)
            cubicTo(56f, 74f, 68f, 80f, 68f, 94f)
            cubicTo(68f, 106f, 60f, 112f, 50f, 112f)
            cubicTo(40f, 112f, 32f, 106f, 32f, 94f)
            cubicTo(32f, 81f, 46f, 76f, 51f, 60f)
            close()
        }
    }
    Canvas(modifier) {
        val glow = .10f + .07f * ember + (if (dark) .38f else .10f) * light
        val reach = size.minDimension * (.44f + .04f * ember + .40f * flare)
        drawCircle(Brush.radialGradient(listOf(ink.copy(glow), Color.Transparent), center, reach), reach)
        val u = size.minDimension / 190f * (1f + .012f * ember + .16f * flare)
        translate(center.x - 50f * u, center.y - 62f * u) {
            scale(u, u, Offset.Zero) {
                drawPath(outer, Brush.verticalGradient(listOf(ink.copy(.10f + .90f * light), ink.copy(.04f + .72f * light)), 0f, 117f))
                drawPath(inner, ink.copy((.16f + .16f * ember) * (1f - light)))
                drawPath(inner, Color.White.copy(.55f * light))
                drawPath(outer, ink.copy(.55f + .15f * ember), style = Stroke(1.6f, join = StrokeJoin.Round))
            }
        }
    }
}
