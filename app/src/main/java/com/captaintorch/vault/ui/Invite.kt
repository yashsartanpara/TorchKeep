package com.captaintorch.vault.ui

import android.animation.ValueAnimator
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.diag.ErrorLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

/** One-time offer to try 2.0. [ready] is true while Classic's home screen is open with nothing on top. */
@Composable
internal fun ExperienceInvite(ready: Boolean, onSwitch: () -> Unit) {
    val look = LocalAppearance.current
    var open by remember { mutableStateOf(false) }
    var skipped by remember { mutableStateOf(false) }
    LaunchedEffect(ready) {
        if (!ready || !look.inviteDue) return@LaunchedEffect
        delay(650) // let the cards settle first
        look.inviteShown() // counted when it appears, so it can never come back
        open = true
    }
    val skip = { if (skipped) open = false else skipped = true }
    VaultDialog(
        open && ready && LocalVaultActive.current, skip,
        if (skipped) "No problem" else "Switch to the new experience?",
        hero = {
            Box(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFFF7F7F7), Color(0xFFBDBDBD)))).padding(top = 12.dp),
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.width(250.dp)) { WalletArt(false, Color(0xFF141414)) } }
        },
        buttons = {
            if (skipped) PrimaryButton({ open = false }, Modifier.weight(1f)) { Text("Got it") }
            else {
                SoftButton(skip, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Not now") }
                PrimaryButton({ open = false; onSwitch() }, Modifier.weight(1f), contentPadding = SideBySide) { ButtonLabel("Yes, switch") }
            }
        },
    ) {
        Swap(skipped, align = Alignment.TopStart) { no ->
            Text(
                if (no) "You can switch any time from the three-dot menu on the home screen."
                else "A fresh new look with faster, smoother animations.",
                Modifier.fillMaxWidth().semantics { if (no) liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The move from Classic to 2.0: a dark (or light) curtain opens from the middle, the torch lights, and its light uncovers the new home. */
internal class Ignition {
    var apply by mutableStateOf<(() -> Unit)?>(null)
        private set

    fun start(change: () -> Unit) {
        if (apply != null) return
        if (ValueAnimator.areAnimatorsEnabled()) apply = change else change()
    }
    fun done() { apply = null }
}

internal val LocalIgnition = staticCompositionLocalOf { Ignition() }

@Composable
internal fun IgnitionHost(ignition: Ignition) {
    val change = ignition.apply ?: return
    val look = LocalAppearance.current
    val dark = look.glassDark(isSystemInDarkTheme())
    val palette = if (dark) Palettes.Graphite else Palettes.Silver
    val haptics = LocalHapticFeedback.current
    val cover = remember { Animatable(0f) }
    val words = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    var lit by remember { mutableStateOf(false) }
    val applied = remember { booleanArrayOf(false) }
    fun applyOnce() { if (!applied[0]) { applied[0] = true; change() } }
    DisposableEffect(Unit) { onDispose { applyOnce(); ignition.done() } } // locked halfway: the choice still counts
    LaunchedEffect(Unit) {
        cover.animateTo(1f, tween(480, easing = Motion.page))
        applyOnce() // the new screens are built while they can't be seen
        repeat(3) { withFrameNanos { } }
        delay(120)
        lit = true
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        launch { words.animateTo(1f, tween(420, easing = Motion.out)) }
        delay(1050)
        launch { words.animateTo(0f, tween(180, easing = Motion.out)) }
        leave.animateTo(1f, tween(720, easing = Motion.reveal))
        ignition.done()
    }
    val edge = remember { Path() }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
            .drawWithContent {
                val c = Offset(size.width / 2, size.height * .44f)
                val reach = hypot(size.width / 2, size.height * .56f) + 4f
                fun ring(r: Float) { edge.rewind(); edge.addOval(Rect(c, r)) }
                val out = leave.value
                if (out > 0f) {
                    val r = reach * out
                    ring(r)
                    clipPath(edge, ClipOp.Difference) { drawRect(palette.bg); this@drawWithContent.drawContent() }
                    // The torch's light runs ahead as a bright, soft rim
                    val glow = 90.dp.toPx()
                    drawCircle(
                        Brush.radialGradient(
                            0f to Color.Transparent, (r / (r + glow)).coerceIn(.01f, .98f) to Color.White.copy(.55f * (1f - out)), 1f to Color.Transparent,
                            center = c, radius = r + glow,
                        ), r + glow, c,
                    )
                    drawCircle(Color.White.copy(.8f * (1f - out)), r, c, style = Stroke(1.5.dp.toPx()))
                } else {
                    ring(reach * cover.value.coerceAtLeast(.001f))
                    clipPath(edge) { drawRect(palette.bg); this@drawWithContent.drawContent() }
                }
            },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val torch = 230.dp
            Box(Modifier.align(Alignment.TopCenter).offset(y = maxHeight * .44f - torch / 2).size(torch).graphicsLayer {
                val s = .8f + .2f * cover.value; scaleX = s; scaleY = s
            }) { Torch(lit, Modifier.fillMaxSize(), palette.text, dark) }
            Column(
                Modifier.align(Alignment.TopCenter).offset(y = maxHeight * .44f + torch / 2 + 6.dp).graphicsLayer {
                    alpha = words.value; translationY = (1f - words.value) * 14.dp.toPx()
                }, horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("TorchKeep 2.0", style = MaterialTheme.typography.headlineMedium, color = palette.text)
            }
        }
    }
}

/** The home screen icon: Classic's blue one or 2.0's glass one. Two launcher entries, one switched on at a time. */
internal object LauncherIcon {
    // Classic keeps the name the launcher entry has always had, so icons already on home screens stay where they are
    private const val CLASSIC = "com.captaintorch.vault.MainActivity"
    private const val GLASS = "com.captaintorch.vault.GlassLauncher"

    /** A page is open over the home screen, maybe a half-filled form: the icon waits until the next time. */
    @Volatile var hold = false

    /** Call only when the app has left the screen: some launchers close the app's window when its icon changes. */
    fun sync(c: Context, modern: Boolean) {
        if (hold) return
        val pm = c.packageManager
        fun set(name: String, on: Boolean) {
            val part = ComponentName(c, name)
            val want = if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            val now = pm.getComponentEnabledSetting(part)
            val isOn = if (now == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) name == CLASSIC else now == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            if (isOn != on) pm.setComponentEnabledSetting(part, want, PackageManager.DONT_KILL_APP)
        }
        runCatching {
            // New one on before the old one goes, so there is always an icon to open the app with
            set(if (modern) GLASS else CLASSIC, true)
            set(if (modern) CLASSIC else GLASS, false)
        }.onFailure { ErrorLog.record(c, "Change app icon", it) }
    }
}
