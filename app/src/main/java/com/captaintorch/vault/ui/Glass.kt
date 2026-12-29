package com.captaintorch.vault.ui

import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.abs

internal val isModern: Boolean @Composable get() = LocalAppearance.current.modern

@Composable
internal fun VaultScaffold(
    floatingDock: Boolean = false,
    topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val modern = isModern
    if (!modern) {
        Scaffold(topBar = topBar, bottomBar = bottomBar, content = content)
        return
    }
    GlassScene {
        val wallpaper = checkNotNull(LocalGlassSource.current)
        val list = if (floatingDock) rememberLayerBackdrop() else null
        Scaffold(
            contentColor = MaterialTheme.colorScheme.onBackground,
            containerColor = Color.Transparent, topBar = { Box(Modifier.pageReveal(rise = false)) { topBar() } },
            bottomBar = {
                if (list == null) bottomBar()
                else CompositionLocalProvider(
                    LocalGlassSource provides rememberCombinedBackdrop(wallpaper, list),
                    content = bottomBar,
                )
            },
        ) { padding ->
            if (list == null) content(padding)
            else Box(Modifier.fillMaxSize().layerBackdrop(list)) { content(padding) }
        }
    }
}

// Opaque base keeps the page below completely hidden during navigation.
@Composable
internal fun Modifier.aurora(): Modifier {
    val base = MaterialTheme.colorScheme.background
    val dark = LocalVaultExtras.current.dark
    return background(base).drawWithCache {
        fun bloom(x: Float, y: Float, c: Color, a: Float) = Brush.radialGradient(
            listOf(c.copy(alpha = a), Color.Transparent),
            Offset(size.width * x, size.height * y), size.minDimension * .94f,
        )
        val halo = bloom(.96f, .18f, if (dark) Color.White else Color.Black, if (dark) .16f else .15f)
        val edge = bloom(.03f, .36f, Color.White, if (dark) .08f else .95f)
        val baseLight = bloom(.8f, 1.05f, if (dark) Color.White else Color.Black, .12f)
        onDrawBehind { drawRect(halo); drawRect(edge); drawRect(baseLight) }
    }
}

/** Frosted pane without live blur. [opaque] is Glass strength Solid: nothing behind shows through. */
@Composable
internal fun Modifier.frosted(shape: Shape, opaque: Boolean = false): Modifier {
    val dark = LocalVaultExtras.current.dark
    val pane = if (dark) Color(0xFF303030) else Color.White
    val rim = if (dark) .36f else .98f
    if (opaque) return clip(shape).background(if (dark) Color(0xFF262628) else Color(0xFFFBFBFB))
        .border(1.dp, if (dark) Color.White.copy(alpha = .14f) else Color.Black.copy(alpha = .08f), shape)
    val see = glassStrength() == GlassStrength.CLEAR
    val a = if (see) .55f else 1f
    return clip(shape).drawWithCache {
        val reflection = Brush.verticalGradient(
            listOf(Color.White.copy(if (dark) .08f else .24f), Color.Transparent),
            endY = size.height.coerceAtLeast(1f) * .42f,
        )
        onDrawBehind { drawRect(reflection) }
    }.background(Brush.linearGradient(listOf(
        pane.copy(alpha = .82f * a), pane.copy(alpha = .44f * a), pane.copy(alpha = .68f * a),
    ))).border(1.dp, Brush.linearGradient(listOf(
        Color.White.copy(alpha = rim), Color.White.copy(alpha = .08f),
        Color.White.copy(alpha = rim * .78f), Color.White.copy(alpha = .18f),
    )), shape)
}

/** Lets a list trade the dock for its own controls, such as the actions for several selected cards. */
internal val LocalDockSlot = staticCompositionLocalOf<MutableState<(@Composable () -> Unit)?>> { mutableStateOf(null) }

@Composable
internal fun DockBar(content: @Composable () -> Unit) {
    Box(Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp).fillMaxWidth()
        .height(68.dp).glass(mute = true), Alignment.CenterStart) { content() }
}

private fun lensSpring(held: Boolean, leads: Boolean): SpringSpec<Float> = when {
    held -> spring(1f, 2600f) // under the finger
    leads -> spring(.8f, 640f)
    else -> spring(.74f, 210f)
}

/** Start and width of the highlight, in tab widths, from where its two ends are (0 = first tab, 1 = second, ...). */
internal fun lensSpan(left: Float, right: Float, tabs: Int = 2): Pair<Float, Float> {
    val last = tabs - 1f
    val start = left.coerceIn(-.02f, last + .02f)
    val end = (1f + right).coerceIn(.98f, tabs + .02f)
    val wide = (end - start).coerceAtLeast(.86f)
    return start.coerceAtMost(tabs + .02f - wide) to wide
}

/** How far a tab's icon leans towards the passing highlight: nothing at rest on either tab, most halfway. */
internal fun lensPull(away: Float): Float =
    if (abs(away) >= 1f) 0f else kotlin.math.sin(abs(away) * Math.PI).toFloat() * kotlin.math.sign(away)

@Composable
internal fun GlassDock(tab: Tab, onTab: (Tab) -> Unit, onAdd: (() -> Unit)?) {
    val cs = MaterialTheme.colorScheme
    var drag by remember { mutableStateOf<Float?>(null) }
    val tabs = Tab.entries.size
    val target = tab.ordinal.toFloat()
    // The highlight's two ends move on their own springs: the front one leaps, the back one catches up, so it stretches like liquid.
    val held = drag != null
    var from by remember { mutableFloatStateOf(target) }
    val goingLeft = target < from
    SideEffect { from = target }
    val left = animateFloatAsState(drag ?: target, lensSpring(held, leads = goingLeft), label = "lens left")
    val right = animateFloatAsState(drag ?: target, lensSpring(held, leads = !goingLeft), label = "lens right")
    Row(
        Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f).height(68.dp).glass(mute = true).padding(6.dp)
            .pointerInput(tab) {
                detectHorizontalDragGestures(
                    onDragStart = { drag = target },
                    onDragCancel = { drag = null },
                    onDragEnd = {
                        onTab(Tab.entries[kotlin.math.round(drag ?: target).toInt().coerceIn(0, tabs - 1)])
                        drag = null
                    },
                ) { change, dx ->
                    change.consume()
                    drag = ((drag ?: target) + dx * tabs / size.width).coerceIn(0f, tabs - 1f)
                }
            }) {
            Box(Modifier.layout { m, c ->
                val (x, wide) = lensSpan(left.value, right.value, tabs)
                val half = c.maxWidth / tabs.toFloat()
                val p = m.measure(androidx.compose.ui.unit.Constraints.fixed((half * wide).toInt(), c.maxHeight))
                layout(c.maxWidth, c.maxHeight) { p.place((half * x).toInt(), 0) }
            }.graphicsLayer { scaleY = 1f - .13f * abs(right.value - left.value).coerceAtMost(1f) }.glass(selected = true, mute = true))
            Row(Modifier.fillMaxSize().selectableGroup()) {
                Tab.entries.forEach { item ->
                    val active = item == tab
                    val place = item.ordinal
                    // A label turns light once the highlight is under it; mid-stretch that is more than one
                    val underLens = place + .5f > left.value && place - .5f < right.value
                    val tint = if (underLens) cs.onPrimary else cs.onSurface
                    val lift by animateFloatAsState(if (active) 1f else 0f, spring(.42f, 380f), label = "tab lift")
                    Column(
                        Modifier.weight(1f).fillMaxHeight().clip(CircleShape).selectable(active, role = Role.Tab) { onTab(item) },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(when (item) { Tab.CREDIT -> Icons.Rounded.CreditCard; Tab.GIFT -> Icons.Rounded.CardGiftcard; Tab.ACCOUNT -> Icons.Rounded.AccountBalance }, null,
                            Modifier.size(23.dp).graphicsLayer {
                                // Pulled along as the highlight passes, then lands with a small bounce
                                translationX = lensPull((left.value + right.value) / 2f - place) * 13.dp.toPx()
                                translationY = -lift * 1.5.dp.toPx()
                                rotationZ = (if (item == Tab.GIFT) 8f else -8f) * lift
                                val s = 1f + .13f * lift; scaleX = s; scaleY = s
                            }, tint)
                        // The dock has a fixed height, so very large text stops here.
                        CapTextScale(1.25f) {
                            Text(when (item) { Tab.CREDIT -> "Cards"; Tab.GIFT -> "Gift cards"; Tab.ACCOUNT -> "Accounts" }, Modifier.graphicsLayer {
                                translationX = lensPull((left.value + right.value) / 2f - place) * 6.dp.toPx()
                            }, style = MaterialTheme.typography.labelMedium, color = tint)
                        }
                    }
                }
            }
        }
        if (onAdd != null) {
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(62.dp).glass(selected = true, mute = true).pressable(onClick = onAdd), Alignment.Center) {
                Icon(Icons.Rounded.Add, when (tab) { Tab.CREDIT -> "Add bank card"; Tab.GIFT -> "Add gift cards"; Tab.ACCOUNT -> "Add bank account" }, Modifier.size(30.dp), cs.onPrimary)
            }
        }
    }
}

@Composable
internal fun EmptyWallet(gift: Boolean, onAdd: () -> Unit, reminders: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        WalletArt(gift)
        Spacer(Modifier.height(24.dp))
        Text(if (gift) "Add a gift card" else "Add your first card", style = type.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(
            if (gift) "Scan a gift card or paste a message to track balances and expiry dates."
            else "Keep your bank cards together, ready to copy in a tap. Everything stays on this phone.",
            Modifier.widthIn(max = 300.dp), color = cs.onSurfaceVariant, style = type.bodyLarge, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(26.dp))
        Row(
            Modifier.heightIn(min = 56.dp).widthIn(min = 196.dp).pressable(onClick = onAdd)
                .glass(selected = true).padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides cs.onPrimary) {
                Icon(if (gift) Icons.Rounded.ContentPaste else Icons.Rounded.Add, null, Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (gift) "Add gift cards" else "Add bank card", style = type.titleSmall)
            }
        }
        if (reminders != null) TextButton(onClick = reminders) { Text("Gift card reminders") }
        else Spacer(Modifier.height(32.dp))
    }
}

internal val LocalWalletMotion = compositionLocalOf { true }

// Small vector scene. Only the illustration moves, with no vault data or screenshot texture.
@Composable
internal fun WalletArt(gift: Boolean, mark: Color = MaterialTheme.colorScheme.primary) {
    val artwork = rememberLayerBackdrop()
    val phase = remember { Animatable(0f) }
    val moving = LocalWalletMotion.current && LocalVaultActive.current
    LaunchedEffect(moving) {
        if (moving) phase.animateTo(1f, infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    }
    val spread = remember { Animatable(0f) }
    LaunchedEffect(gift) { spread.animateTo(1f, spring(.58f, 115f)) }
    Box(Modifier.widthIn(max = 330.dp).fillMaxWidth().aspectRatio(1.35f)) {
        Canvas(Modifier.matchParentSize().layerBackdrop(artwork)) {
            val u = size.width / 330f
            scale(u, u, Offset.Zero) {
                val t = phase.value
                val p = spread.value
                val white = Color.White
                val ink = Color(0xFF161616)
                val silver = Color(0xFF858585)
                scale(1f, .14f, Offset(163f, 222f)) {
                    drawCircle(Brush.radialGradient(listOf(ink.copy(.28f), Color.Transparent), Offset(163f,222f), 115f), 115f, Offset(163f,222f))
                }
                fun card(x: Float, y: Float, angle: Float, colors: List<Color>, front: Boolean) {
                    translate(x, y) {
                        rotate(angle, Offset(105f, 66f)) {
                            val r = CornerRadius(18f)
                            val rect = Size(210f, 132f)
                            drawRoundRect(ink.copy(.15f), Offset(0f, 4f), rect, r)
                            drawRoundRect(Brush.linearGradient(colors, Offset.Zero, Offset(210f,132f)), Offset.Zero, rect, r)
                            val mask = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, rect), r)) }
                            clipPath(mask) {
                                repeat(32) { i ->
                                    drawCircle(white.copy(.23f), 42f + i * 3.4f, Offset(203f, 133f - i * 1.6f), style = Stroke(.7f))
                                }
                                drawCircle(Brush.radialGradient(listOf(white.copy(.46f), Color.Transparent), Offset(48f + t * 125f, -7f), 94f), 94f, Offset(48f + t * 125f, -7f))
                            }
                            drawRoundRect(white.copy(.72f), Offset.Zero, rect, r, style = Stroke(1.3f))
                            if (front && gift) {
                                drawRect(white.copy(.44f), Offset(50f,0f), Size(18f,132f))
                                drawRect(white.copy(.44f), Offset(0f,56f), Size(210f,18f))
                                repeat(2) { i -> rotate(if (i == 0) 38f else -38f, Offset(59f,65f)) {
                                    drawOval(white, Offset(46f,22f), Size(26f,43f), style = Stroke(5f))
                                } }
                            } else if (front) {
                                drawRoundRect(Brush.linearGradient(listOf(Color(0xFFBDBDBD), Color(0xFFFFFFFF), Color(0xFF909090)), Offset(21f,23f), Offset(56f,49f)), Offset(21f,23f), Size(35f,26f), CornerRadius(6f))
                                repeat(2) { i -> drawLine(Color(0x88404040), Offset(21f,32f+i*8), Offset(56f,32f+i*8), .9f) }
                                drawRoundRect(Color(0xFFEDEDED), Offset(32f,27f), Size(13f,18f), CornerRadius(4f))
                                repeat(3) { i -> val a = 7f + i * 5; drawArc(white, -35f,70f,false, Offset(169f-a,31f-a), Size(2*a,2*a),style=Stroke(2f,cap=StrokeCap.Round)) }
                                repeat(12) { i -> drawCircle(white.copy(.87f), 2.6f, Offset(24f + i * 9 + (i/4)*8, 85f)) }
                                drawRoundRect(white.copy(.62f), Offset(21f,103f), Size(66f,5f), CornerRadius(3f))
                            }
                        }
                    }
                }
                card(59f, 62f - 21*p + 4*t, 13f*p + 3*t, listOf(Color(0xFF737373),Color(0xFFFDFDFD)), false)
                card(51f, 63f - 6*t, -10f*p - 2*t, listOf(silver, ink, Color(0xFF040404)), true)
                for ((x,y,s) in listOf(Triple(31f,58f,9f),Triple(282f,33f,5f),Triple(303f,130f,8f),Triple(61f,202f,5f))) {
                    translate(x,y) { rotate(20f*t, Offset.Zero) {
                        val a = s * (.8f + .4f*t)
                        drawPath(Path().apply {
                            moveTo(0f,-a); quadraticTo(0f,0f,a,0f); quadraticTo(0f,0f,0f,a)
                            quadraticTo(0f,0f,-a,0f); quadraticTo(0f,0f,0f,-a)
                        }, silver)
                    } }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 42.dp, bottom = 36.dp)
            .graphicsLayer { translationY = phase.value * 6.dp.toPx(); rotationZ = 8f - phase.value * 6f }
            .size(78.dp).glass(RoundedCornerShape(26.dp), artwork, clear = true), Alignment.Center) {
            Icon(if (gift) Icons.Rounded.Redeem else Icons.Rounded.VerifiedUser, null, Modifier.size(36.dp), mark)
        }
    }
}

@Composable
internal fun GlassTitle() {
    CapTextScale(1.12f) { Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(30.dp), MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text("TorchKeep", style = MaterialTheme.typography.headlineSmall, maxLines = 1)
    } }
}

@Composable
internal fun Modifier.giftFoil() = if (isModern) background(
    Brush.linearGradient(listOf(Color(0xFF111111), Color(0xFF373737), Color(0xFF565656))),
).foil() else this

internal fun Modifier.foil() = drawWithCache {
    val light = Brush.radialGradient(listOf(Color.White.copy(.18f), Color.Transparent),
        Offset(size.width * .8f, 0f), size.width * .68f)
    val paths = List(31) { index ->
        val t = index / 30f
        Path().apply {
            moveTo(size.width * (.15f + t * .52f), size.height)
            cubicTo(size.width * .54f, size.height * (.31f + t), size.width * (.8f + t * .3f),
                size.height * (1f - t * 1.6f), size.width, size.height * (.54f - t * .88f))
        }
    }
    onDrawBehind {
        drawRect(light)
        paths.forEach { drawPath(it, Color.White.copy(.16f), style = Stroke(.7.dp.toPx())) }
    }
}

@Composable
internal fun GlassPreferences(a: Appearance, change: (() -> Unit) -> Unit) {
    val type = MaterialTheme.typography
    Text("Theme", Modifier.padding(top = 24.dp, bottom = 12.dp), style = type.titleMedium)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(ThemeChoice.SYSTEM, ThemeChoice.LIGHT, ThemeChoice.DARK).forEach { mode ->
            val selected = mode == a.glassTheme
            val shape = RoundedCornerShape(20.dp)
            Column(Modifier.weight(1f).glass(shape)
                .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
                .selectable(selected, role = Role.RadioButton) { change { a.setGlassMode(mode) } }
                .padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(13.dp))) {
                    fun paint(p: Palette) {
                        drawRect(p.bg)
                        drawRoundRect(p.ownAccent, Offset(size.width*.09f, size.height*.14f),
                            Size(size.width*.82f, size.height*.46f), CornerRadius(8.dp.toPx()))
                        repeat(2) { i -> drawRoundRect(p.muted.copy(.6f), Offset(size.width*.09f, size.height*(.71f+i*.1f)),
                            Size(size.width*(.68f-i*.24f), 3.dp.toPx()), CornerRadius(3.dp.toPx())) }
                    }
                    paint(if (mode.dark) Palettes.Graphite else Palettes.Silver)
                    if (mode == ThemeChoice.SYSTEM) clipRect(left = size.width/2) { paint(Palettes.Graphite) }
                }
                Text(mode.label, Modifier.padding(top = 7.dp), style = type.labelLarge)
            }
        }
    }
    Text("Glass", Modifier.padding(top = 24.dp, bottom = 12.dp), style = type.titleMedium)
    Segmented(GlassStrength.entries.map { Segment(it, it.label) }, a.glassStrength,
        { change { a.pickGlassStrength(it) } }, Modifier.fillMaxWidth(), height = 48.dp)
    Text(
        if (highContrastText()) "High contrast text is on in your phone's settings, so the glass is solid."
        else "Clear shows more of what's behind. Solid is easiest to read and lightest on the battery.",
        Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp), style = type.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text("Text size", Modifier.padding(top = 24.dp, bottom = 12.dp), style = type.titleMedium)
    Segmented(TextSize.entries.map { Segment(it, it.label) }, a.glassSize,
        { change { a.setGlassScale(it) } }, Modifier.fillMaxWidth(), height = 48.dp)
    Spacer(Modifier.height(24.dp))
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Glass", style = type.headlineMedium)
            Text("Classic keeps your previous theme, font and text size.", style = type.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Keep the list's last action reachable while earlier rows travel behind the dock.
internal fun PaddingValues.withoutBottom(): PaddingValues = object : PaddingValues by this {
    override fun calculateBottomPadding() = 0.dp
}
