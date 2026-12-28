package com.captaintorch.vault.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.CreditCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class TourStep(val title: String, val body: String) {
    SWIPE("Swipe a card", "Left to copy, pay or share. Right to pin, edit or delete. Gift cards swipe too."),
    VIEW("Choose your view", "Tap the sliders for full cards, a stack or a compact list."),
}

/** What 2.0 hides behind gestures and icons, in two short looks. Only a sample card is shown, so it works with an empty wallet too. */
@Composable
internal fun QuickTour(open: Boolean, empty: Boolean, onSkip: () -> Unit, onDone: () -> Unit, onAdd: () -> Unit) {
    var at by remember { mutableIntStateOf(0) }
    LaunchedEffect(open) { if (open) at = 0 }
    val step = TourStep.entries[at]
    val last = at == TourStep.entries.lastIndex
    VaultDialog(
        open, onSkip, step.title,
        hero = {
            val dark = LocalVaultExtras.current.dark
            Box(
                Modifier.fillMaxWidth().height(224.dp).clipToBounds()
                    .background(Brush.linearGradient(if (dark) listOf(Color(0xFF6A6A6A), Color(0xFF3A3A3A)) else listOf(Color(0xFFF4F4F4), Color(0xFFC6C6C6))))
                    .clearAndSetSemantics { },
                Alignment.Center,
            ) {
                // The dialog is its own window: its glass can't use the picture of the screen behind it.
                CompositionLocalProvider(LocalGlassSource provides null) {
                    Swap(step) {
                        when (it) {
                            TourStep.SWIPE -> SwipeDemo()
                            TourStep.VIEW -> ViewDemo()
                        }
                    }
                }
            }
        },
        buttons = {
            val pair = Modifier.weight(1f)
            when {
                !last -> {
                    SoftButton(onSkip, pair.heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Skip") }
                    PrimaryButton({ at++ }, pair, contentPadding = SideBySide) { ButtonLabel("Next") }
                }
                empty -> {
                    SoftButton(onDone, pair.heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Later") }
                    PrimaryButton(onAdd, pair, contentPadding = SideBySide) { ButtonLabel("Add a card") }
                }
                else -> PrimaryButton(onDone, pair) { Text("Got it") }
            }
        },
    ) {
        Swap(step, align = Alignment.TopStart) {
            Text(it.body, Modifier.fillMaxWidth().heightIn(min = 42.dp).semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp)
                .clearAndSetSemantics { contentDescription = "Step ${at + 1} of ${TourStep.entries.size}" },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TourStep.entries.forEach {
                val on = it == step
                val width by animateDpAsState(if (on) 20.dp else 6.dp, label = "Step")
                Box(Modifier.size(width, 6.dp).background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(.25f), CircleShape))
            }
        }
    }
}

/** Where the finger would be. */
@Composable
private fun Finger(modifier: Modifier) =
    Box(modifier.size(34.dp).shadow(6.dp, CircleShape).background(Color.White.copy(.85f), CircleShape).border(1.dp, Color.Black.copy(.25f), CircleShape))

/** The real swipe on a sample card. Its buttons do nothing. */
@Composable
private fun SwipeDemo() {
    val card = remember { CreditCard(bank = "Your bank", name = "Sample card", number = "") }
    var tray by remember { mutableStateOf<Tray?>(null) }
    var tried by remember { mutableStateOf(false) }
    val x = remember { Animatable(0f) }
    val touch = remember { Animatable(0f) }
    LaunchedEffect(tried) {
        if (tried) { touch.snapTo(0f); return@LaunchedEffect }
        while (true) {
            for (side in Tray.entries) {
                x.snapTo(-side.direction * 45f)
                delay(450)
                touch.animateTo(1f, tween(160))
                launch { delay(130); tray = side }
                x.animateTo(side.direction * 45f, tween(420, easing = Motion.page))
                touch.animateTo(0f, tween(160))
                delay(1350)
                tray = null
                delay(250)
            }
        }
    }
    Box(Modifier.padding(horizontal = 30.dp), Alignment.Center) {
        SwipeFrame(
            "tour", "", compact = false, collapsed = false, dragging = false, hint = false, open = tray,
            onTray = { tried = true; tray = it }, onHint = { tried = true }, piled = true,
            actions = { modifier, progress, _, manage ->
                TrayActions(modifier, if (manage) 3 else 4, progress, false) { action ->
                    if (manage) {
                        action(0, "Pin", Icons.Rounded.PushPin) { }
                        action(1, "Edit", Icons.Rounded.Edit) { }
                        action(2, "Delete", Icons.Rounded.DeleteOutline) { }
                    } else {
                        action(0, "Number", Icons.Rounded.ContentCopy) { }
                        action(1, "CVV", Icons.Rounded.Password) { }
                        action(2, "Pay", Icons.Rounded.ShoppingCartCheckout) { }
                        action(3, "Share", Icons.Rounded.Share) { }
                    }
                }
            },
        ) { CardTile(card, height = 172.dp) }
        Finger(Modifier.graphicsLayer { translationX = x.value.dp.toPx(); alpha = touch.value; val s = 1.3f - .3f * touch.value; scaleX = s; scaleY = s })
    }
}

private val SHADES = listOf(
    listOf(Color(0xFF3B3B3B), Color(0xFF0E0E0E)), listOf(Color(0xFF8C8C8C), Color(0xFF565656)), listOf(Color(0xFFF2F2F2), Color(0xFFBEBEBE)),
)

@Composable
private fun MiniCard(shade: Int, height: Dp, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    val ink = if (shade == 2) Color(0xFF222222) else Color.White
    Box(modifier.fillMaxWidth().height(height).shadow(5.dp, shape).background(Brush.linearGradient(SHADES[shade]), shape)
        .border(1.dp, Color.White.copy(.22f), shape).padding(horizontal = 14.dp, vertical = 11.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(16.dp, 12.dp).background(ink.copy(.55f), RoundedCornerShape(3.dp)))
            Box(Modifier.size(64.dp, 6.dp).background(ink.copy(.75f), CircleShape))
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 3.dp).size(26.dp, 6.dp).background(ink.copy(.4f), CircleShape))
    }
}

/** The sliders button, and the three layouts behind it. */
@Composable
private fun ViewDemo() {
    var view by remember { mutableStateOf(CardView.CARDS) }
    val press = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1100)
            press.animateTo(1f, tween(150))
            view = CardView.entries[(view.ordinal + 1) % CardView.entries.size]
            press.animateTo(0f, tween(260))
        }
    }
    val cs = MaterialTheme.colorScheme
    Column(Modifier.width(250.dp).fillMaxHeight().padding(top = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Swap(view, align = Alignment.CenterStart) {
                Text(when (it) { CardView.CARDS -> "Full cards"; CardView.STACK -> "Stacked"; CardView.COMPACT -> "Compact" },
                    style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.glass().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp), Alignment.Center) { Icon(Icons.Rounded.Search, null, Modifier.size(20.dp), cs.onSurface.copy(.45f)) }
                Box(Modifier.size(36.dp).graphicsLayer { val s = 1f - .14f * press.value; scaleX = s; scaleY = s }.background(cs.primary, CircleShape), Alignment.Center) {
                    Icon(Icons.Rounded.Tune, null, Modifier.size(20.dp), cs.onPrimary)
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 14.dp)) {
            repeat(3) { i ->
                val y by animateDpAsState(when (view) { CardView.CARDS -> 104.dp; CardView.STACK -> 30.dp; CardView.COMPACT -> 44.dp } * i, spring(.82f, 320f), label = "Row")
                val h by animateDpAsState(if (view == CardView.COMPACT) 36.dp else 94.dp, spring(.82f, 320f), label = "Height")
                MiniCard(i, h, Modifier.offset(y = y))
            }
        }
    }
}
