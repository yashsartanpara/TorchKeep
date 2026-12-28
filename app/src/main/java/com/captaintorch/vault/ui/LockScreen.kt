package com.captaintorch.vault.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import com.captaintorch.vault.R
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Lock screen of TorchKeep 2.0: the glass logo, whose glow flares as the vault opens. */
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

/**
 * The Glass look's logo, the glass card with a flame in its keyhole (same drawing as the Glass launcher icon and launch screen).
 * Unlit it rests on a faint glow that breathes; lit, the glow flares and the logo lifts as the vault opens.
 */
@Composable
internal fun Torch(lit: Boolean, modifier: Modifier, ink: Color = MaterialTheme.colorScheme.onBackground, dark: Boolean = LocalVaultExtras.current.dark) {
    val light by animateFloatAsState(if (lit) 1f else 0f, tween(220, easing = Motion.out), label = "Torch")
    val flare by animateFloatAsState(if (lit) 1f else 0f, tween(420, easing = Motion.out), label = "Flare")
    val ember by rememberInfiniteTransition(label = "Ember").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Ember")
    val logo = painterResource(R.drawable.ic_glass_logo)
    Box(modifier.drawBehind {
        val glow = .10f + .07f * ember + (if (dark) .38f else .14f) * light
        val reach = size.minDimension * (.44f + .04f * ember + .40f * flare)
        drawCircle(Brush.radialGradient(listOf(ink.copy(glow), Color.Transparent), center, reach), reach)
    }, contentAlignment = Alignment.Center) {
        Image(logo, null, Modifier.fillMaxSize(.6f).graphicsLayer {
            val s = 1f + .012f * ember + .10f * flare
            scaleX = s; scaleY = s
            shadowElevation = 10.dp.toPx() * (.6f + .4f * light)
            shape = androidx.compose.foundation.shape.RoundedCornerShape(25)
            clip = true
        })
    }
}
