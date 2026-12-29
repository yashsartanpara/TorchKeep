package com.captaintorch.vault.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.CreditCard
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlin.math.abs

internal enum class Tray(val direction: Float) { QUICK(-1f), MANAGE(1f) }
internal data class OpenTray(val id: String, val tray: Tray)

internal fun trayScroll(top: Float, height: Float, bottom: Float): Float = when {
    top + height > bottom -> top + height - bottom
    top < 0f -> top
    else -> 0f
}

internal fun trayAt(distance: Float): Tray? = when {
    distance <= -.52f -> Tray.QUICK
    distance >= .52f -> Tray.MANAGE
    else -> null
}

@Composable
internal fun SwipeCard(
    card: CreditCard, compact: Boolean, collapsed: Boolean, dragging: Boolean, hint: Boolean,
    open: Tray?, onTray: (Tray?) -> Unit, onHint: () -> Unit,
    pin: () -> Unit, edit: () -> Unit, delete: () -> Unit, share: () -> Unit, piled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val pay = rememberCardPay(card)
    SwipeFrame(card.id, card.last4, compact, collapsed, dragging, hint, onTray = onTray, open = open,
        onHint = onHint, actions = { modifier, progress, allow, manage ->
            CardActions(modifier, card, progress, allow, manage, share, pay,
                pin = { onTray(null); pin() }, edit = { onTray(null); edit() }, delete = { onTray(null); delete() })
        }, piled = piled, content = content)
}

@Composable
internal fun SwipeFrame(
    id: String, ending: String, compact: Boolean, collapsed: Boolean, dragging: Boolean, hint: Boolean,
    open: Tray?, onTray: (Tray?) -> Unit, onHint: () -> Unit,
    actions: @Composable (Modifier, () -> Float, Boolean, Boolean) -> Unit,
    /** Only its band shows in the pile, where the menu would sit on the card's details. */
    piled: Boolean = false,
    content: @Composable () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val look = LocalAppearance.current
    val dots = showCardDots()
    // The details page shows the card without them, so they fade in once it has landed.
    val flight = LocalCardFlight.current
    val away by remember(id) { derivedStateOf { flight.id == id && id !in flight.thumbs } }
    val dotsAlpha = animateFloatAsState(if (away) 0f else 1f, if (away) snap() else Motion.std(180), label = "Dots")
    // Where the card is, -1..1. Read only while placing and drawing: a swipe moves layers and rebuilds nothing.
    val travel = remember { mutableFloatStateOf(open?.direction ?: 0f) }
    val speed = remember { floatArrayOf(0f) }
    var held by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val demo = remember { Animatable(0f) }
    val target = open?.direction ?: 0f
    LaunchedEffect(target, held) {
        if (!held) animate(travel.floatValue, target, speed[0], spring(.76f, 460f)) { value, velocity ->
            travel.floatValue = value
            speed[0] = velocity
        }
    }
    val position = remember { { (travel.floatValue + demo.value).coerceIn(-1.06f, 1.06f) } }
    val progress = remember { { abs(position()).coerceAtMost(1f) } }
    val aside by remember { derivedStateOf { progress() > 0f } }
    val nearRest by remember { derivedStateOf { progress() < .25f } }
    val trayShown by remember { derivedStateOf { progress() > .015f } }
    val toRight by remember { derivedStateOf { position() > 0f } }
    val ready by remember(target) { derivedStateOf { progress() > .75f && position() * target > 0f } }
    val gap = if (compact) .14f else .17f
    val currentTarget by rememberUpdatedState(target)
    val change by rememberUpdatedState(onTray)
    val finishHint by rememberUpdatedState(onHint)
    val source = rememberLayerBackdrop()
    val wallpaper = LocalGlassSource.current
    val backdrop = if (wallpaper != null) rememberCombinedBackdrop(wallpaper, source) else source
    LaunchedEffect(hint, dragging, menu, open, held) {
        demo.snapTo(0f)
        if (hint && !dragging && !menu && open == null && !held) {
            delay(950)
            demo.animateTo(-.68f, tween(360, easing = Motion.out))
            delay(500)
            demo.animateTo(0f, Motion.panel())
            finishHint()
        }
    }
    Box(Modifier.fillMaxWidth().pointerInput(id, dragging) {
        if (dragging) return@pointerInput
        var previous: Tray? = null
        detectHorizontalDragGestures(
            onDragStart = {
                finishHint()
                previous = trayAt(currentTarget)
                speed[0] = 0f
                held = true
            },
            onHorizontalDrag = { pointer, dx ->
                pointer.consume()
                val next = (travel.floatValue + dx / (size.width * .20f)).coerceIn(-1f, 1f)
                travel.floatValue = next
                val side = trayAt(next)
                if (previous != side && side != null) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                previous = side
            },
            onDragCancel = { held = false },
            onDragEnd = {
                // Gestures only expose buttons. Even a full swipe never triggers a card operation.
                val side = trayAt(travel.floatValue)
                if (side != null) look.countSwipe()
                change(side)
                held = false
            },
        )
    }) {
        Column {
            // Only an open tray needs a picture of the card to bend.
            Box(Modifier.fillMaxWidth().then(if (aside) Modifier.layerBackdrop(source) else Modifier).graphicsLayer {
                val at = position()
                translationX = at * size.width * gap
                rotationZ = at * 2.2f
                scaleX = 1f - .045f * progress()
                scaleY = scaleX
            }.flightOrigin(id)) {
                content()
                if ((dots && !piled || menu) && !dragging && open == null && nearRest) Box(Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 5.dp).graphicsLayer { alpha = dotsAlpha.value }) {
                    IconButton({
                        finishHint()
                        menu = true
                    }) {
                        Box(Modifier.size(30.dp).background(Color.Black.copy(.36f), CircleShape), Alignment.Center) {
                            Icon(Icons.Rounded.MoreHoriz, "Actions for card ending ${ending}",
                                Modifier.size(20.dp), Color.White)
                        }
                    }
                    VaultMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text("Quick actions") }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                            onClick = { menu = false; onTray(Tray.QUICK) })
                        DropdownMenuItem(text = { Text("Manage card") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                            onClick = { menu = false; onTray(Tray.MANAGE) })
                    }
                }
            }
            if (compact) Spacer(Modifier.layout { _, _ -> layout(0, (82.dp * progress()).roundToPx()) {} })
        }
        if (open != null && !collapsed) {
            Column(Modifier.align(if (toRight) Alignment.TopStart else Alignment.TopEnd)
                .padding(top = if (compact) 5.dp else 6.dp)
                .graphicsLayer { alpha = progress() }.clickable { onTray(null) },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(48.dp).glass(), Alignment.Center) {
                    Icon(Icons.Rounded.Close, "Close actions", Modifier.size(20.dp))
                }
                if (!compact) {
                    Spacer(Modifier.height(3.dp))
                    Text(ending, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (trayShown && !collapsed) {
            val allow = open != null && !held && ready
            val trayModifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth().graphicsLayer {
                    val p = progress()
                    alpha = (p * 1.6f).coerceAtMost(1f)
                    translationY = (1f - p) * 18.dp.toPx()
                    scaleX = .88f + .12f * p
                    scaleY = scaleX
                }.glass(RoundedCornerShape(22.dp), backdrop)
                .background(MaterialTheme.colorScheme.background.copy(.25f), RoundedCornerShape(22.dp))
            key(toRight) { actions(trayModifier, progress, allow, toRight) }
        }
    }
}
