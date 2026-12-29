package com.captaintorch.vault.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.zIndex
import com.captaintorch.vault.data.CreditCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class TourStep(val title: String, val body: String) {
    SWIPE("Swipe a card", "Left to copy, pay or share. Right to pin, edit or delete. Gift cards swipe too."),
    VIEW("View, sort and filter", "One button for all three: change the layout, the order, or which cards show."),
    MOVE("Drag to arrange", "Hold a card, then drag it to where you want it."),
    ACCOUNTS("Bank accounts", "Keep account numbers and IFSC codes in the Accounts tab. Paste a message to fill them in, then share them in one tap."),
}

/** What Glass hides behind gestures and icons, and the Accounts tab, in four short looks. Only a sample card is shown, so it works with an empty wallet too. */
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
                            TourStep.MOVE -> MoveDemo()
                            TourStep.ACCOUNTS -> AccountDemo()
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
        // Last step: the way back, so trying Glass never feels like a one-way door
        if (last) Text(
            "Prefer the old look? Classic is one tap away in Settings.",
            Modifier.fillMaxWidth().padding(top = 12.dp), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** Where the finger would be. */
@Composable
private fun Finger(modifier: Modifier) =
    Box(modifier.size(34.dp).shadow(6.dp, CircleShape).background(Color.White.copy(.85f), CircleShape).border(1.dp, Color.Black.copy(.25f), CircleShape))

/** The real swipe on a sample card. Its buttons do nothing. Three a side: a fourth is cut off in the narrow dialog on small phones. */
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
                TrayActions(modifier, 3, progress, false) { action ->
                    if (manage) {
                        action(0, "Pin", Icons.Rounded.PushPin) { }
                        action(1, "Edit", Icons.Rounded.Edit) { }
                        action(2, "Delete", Icons.Rounded.DeleteOutline) { }
                    } else {
                        action(0, "Number", Icons.Rounded.ContentCopy) { }
                        action(1, "Pay", Icons.Rounded.ShoppingCartCheckout) { }
                        action(2, "Share", Icons.Rounded.Share) { }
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

private enum class Look(val label: String) { CARDS("Full cards"), STACK("Stacked"), COMPACT("Compact"), SORT("Sorted"), FILTER("Filtered") }

/** The sliders button, and what is behind it: the layouts, then sorting, then filtering. */
@Composable
private fun ViewDemo() {
    var look by remember { mutableStateOf(Look.CARDS) }
    val press = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(900)
            press.animateTo(1f, tween(150))
            look = Look.entries[(look.ordinal + 1) % Look.entries.size]
            press.animateTo(0f, tween(260))
        }
    }
    val cs = MaterialTheme.colorScheme
    Column(Modifier.width(250.dp).fillMaxHeight().padding(top = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Swap(look, align = Alignment.CenterStart) { Text(it.label, style = MaterialTheme.typography.titleMedium, color = cs.onSurface) }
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
                val place = when (look) { Look.SORT -> 2 - i; Look.FILTER -> if (i == 1) 0 else i; else -> i }
                val gap = when (look) { Look.CARDS -> 104.dp; Look.STACK -> 30.dp; else -> 44.dp }
                val y by animateDpAsState(gap * place, spring(.82f, 320f), label = "Row")
                val h by animateDpAsState(if (look == Look.CARDS || look == Look.STACK) 94.dp else 36.dp, spring(.82f, 320f), label = "Height")
                val seen by animateFloatAsState(if (look == Look.FILTER && i != 1) 0f else 1f, tween(220), label = "Seen")
                MiniCard(i, h, Modifier.offset(y = y).graphicsLayer { alpha = seen })
            }
        }
    }
}

/** The bottom card is held, lifted and dropped on top, over and over. */
@Composable
private fun MoveDemo() {
    var order by remember { mutableStateOf(listOf(0, 1, 2)) }
    var held by remember { mutableStateOf<Int?>(null) }
    var spot by remember { mutableIntStateOf(2) }
    val touch = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            spot = 2 // moves back while it can't be seen
            delay(800)
            val card = order.last()
            touch.animateTo(1f, tween(180))
            delay(320) // the hold
            held = card
            delay(260)
            order = listOf(card) + order.dropLast(1)
            spot = 0
            delay(620)
            held = null
            touch.animateTo(0f, tween(180))
        }
    }
    val row = 58.dp
    val finger by animateDpAsState(row * spot, spring(.86f, 200f), label = "Finger")
    Box(Modifier.width(250.dp).height(row * 3)) {
        for (card in 0..2) key(card) {
            val up = held == card
            val y by animateDpAsState(row * order.indexOf(card), spring(.86f, 200f), label = "Place")
            val lift by animateFloatAsState(if (up) 1f else 0f, spring(.7f, 400f), label = "Lift")
            MiniCard(card, 50.dp, Modifier.zIndex(if (up || lift > .01f) 1f else 0f).offset(y = y).graphicsLayer { val s = 1f + .06f * lift; scaleX = s; scaleY = s })
        }
        Finger(Modifier.zIndex(2f).align(Alignment.TopCenter).offset(y = finger + 8.dp).graphicsLayer { alpha = touch.value })
    }
}

/** A copied message is pasted, and becomes a saved account ready to share. Sample details only. */
@Composable
private fun AccountDemo() {
    var saved by remember { mutableStateOf(false) }
    val touch = remember { Animatable(0f) }
    val share = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            saved = false
            delay(1100)
            touch.animateTo(1f, tween(160))
            delay(140)
            saved = true
            touch.animateTo(0f, tween(200))
            delay(700)
            repeat(2) { share.animateTo(1f, tween(180)); share.animateTo(0f, tween(260)) }
            delay(1500)
        }
    }
    val cs = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Box(Modifier.width(260.dp).height(190.dp), Alignment.Center) {
        val message by animateFloatAsState(if (saved) 0f else 1f, tween(260), label = "Message")
        // The copied message, as it would arrive in a chat
        Column(
            Modifier.fillMaxWidth().graphicsLayer { alpha = message; translationY = (1f - message) * -16.dp.toPx() }
                .shadow(5.dp, RoundedCornerShape(16.dp)).background(cs.surface, RoundedCornerShape(16.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            listOf("Account number: 1234 5678 9012", "IFSC: ABCD0001234", "Account holder: Your Name").forEach {
                Text(it, style = type.bodySmall, color = cs.onSurface)
            }
            Row(Modifier.padding(top = 8.dp).align(Alignment.End).background(cs.primary, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ContentPaste, null, Modifier.size(14.dp), cs.onPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Paste", style = type.labelMedium, color = cs.onPrimary)
            }
        }
        Finger(Modifier.align(Alignment.BottomEnd).offset(x = (-14).dp, y = (-22).dp).graphicsLayer { alpha = touch.value })
        // The saved account
        val row by animateFloatAsState(if (saved) 1f else 0f, spring(.8f, 300f), label = "Account")
        Row(
            Modifier.fillMaxWidth().graphicsLayer { alpha = row; translationY = (1f - row) * 22.dp.toPx() }
                .glass(RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(38.dp).background(Color.White, RoundedCornerShape(11.dp)), Alignment.Center) {
                Icon(Icons.Rounded.AccountBalance, null, Modifier.size(22.dp), Color(0xFF333333))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Your bank", style = type.titleSmall, color = cs.onSurface)
                Text("•••• 9012  ·  ABCD0001234", style = type.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
            }
            Box(Modifier.size(34.dp).graphicsLayer { val k = 1f + .18f * share.value; scaleX = k; scaleY = k }
                .background(cs.primary, CircleShape), Alignment.Center) {
                Icon(Icons.Rounded.Share, null, Modifier.size(17.dp), cs.onPrimary)
            }
        }
    }
}
