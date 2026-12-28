package com.captaintorch.vault.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import kotlinx.coroutines.delay

/** A message at the top of the screen. It names what happened, never a card's number, code or PIN. */
internal class Notice(
    val title: String,
    val detail: String? = null,
    val icon: ImageVector = Icons.Rounded.CheckCircle,
    /** Finish of the card it is about, shown as a tiny card in place of the icon. */
    val art: Brush? = null,
    val action: String? = null,
    /** Kept until it has been shown in full, whatever else is copied meanwhile. */
    val mustSee: Boolean = false,
    val onAction: () -> Unit = {},
) {
    val millis get() = when {
        action != null || mustSee -> 6500L
        detail != null -> 4200L
        else -> 1700L
    }
}

/** TorchKeep 2.0's messages. Used from the main thread only. */
internal object Notices {
    var queue by mutableStateOf<List<Notice>>(emptyList())
        private set
    /** True while 2.0 is unlocked and on screen; otherwise callers fall back to an Android toast. */
    var onScreen = false
        private set

    /** The newest message replaces the last one; [Notice.mustSee] ones wait their turn behind it. */
    fun show(n: Notice) { queue = if (n.mustSee) queue + n else listOf(n) + queue.filter { it.mustSee } }
    fun done(n: Notice) { queue = queue - n }
    fun start() { onScreen = true }
    fun stop() { onScreen = false; queue = emptyList() }
}

@Composable
internal fun NoticeHost(modifier: Modifier = Modifier) {
    LifecycleStartEffect(Unit) {
        Notices.start()
        onStopOrDispose { Notices.stop() }
    }
    val haptics = LocalHapticFeedback.current
    val access = LocalAccessibilityManager.current
    val now = Notices.queue.firstOrNull()
    LaunchedEffect(now) {
        if (now == null) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        delay(access?.calculateRecommendedTimeoutMillis(now.millis, true, true, now.action != null) ?: now.millis)
        Notices.done(now)
    }
    AnimatedContent(now, modifier, transitionSpec = {
        (slideInVertically(Motion.quick()) { -it } + fadeIn(Motion.std(140)) + scaleIn(Motion.quick(), .86f)) togetherWith
            (slideOutVertically(Motion.std(200)) { -it / 2 } + fadeOut(Motion.std(150))) using SizeTransform(clip = false)
    }, contentAlignment = Alignment.TopCenter, label = "Notice") { n ->
        if (n == null) Spacer(Modifier.size(1.dp))
        else NoticePill(n.title, n.detail, n.icon, n.art, n.action, Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            .draggable(rememberDraggableState { if (it < -6f) Notices.done(n) }, Orientation.Vertical)) {
            Notices.done(n); n.onAction()
        }
    }
}

@Composable
internal fun NoticePill(
    title: String, detail: String?, icon: ImageVector?, art: Brush?, action: String?,
    modifier: Modifier = Modifier, onAction: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ink = cs.inverseOnSurface
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.widthIn(max = 440.dp).shadow(14.dp, shape, ambientColor = Color.Black.copy(.5f), spotColor = Color.Black.copy(.5f))
            .background(cs.inverseSurface, shape).heightIn(min = 44.dp)
            .padding(start = if (icon == null && art == null) 20.dp else 14.dp, end = if (action != null) 8.dp else 20.dp, top = 8.dp, bottom = 8.dp)
            .semantics(mergeDescendants = action == null) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (art != null) TinyCard(art) else if (icon != null) Icon(icon, null, Modifier.size(20.dp), ink)
        Column(Modifier.weight(1f, fill = false).padding(vertical = 2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = ink)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = ink.copy(.74f))
        }
        if (action != null) Box(
            Modifier.clip(CircleShape).background(ink.copy(.15f)).clickable(onClick = onAction)
                .heightIn(min = 44.dp).padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) { Text(action, style = MaterialTheme.typography.labelLarge, color = ink) }
    }
}

@Composable
private fun TinyCard(art: Brush, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(6.dp)
    Box(modifier.size(42.dp, 27.dp).clip(shape).background(art)) {
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.White.copy(.22f), Color.Transparent))))
        Box(Modifier.padding(start = 6.dp, top = 9.dp).size(8.dp, 6.dp).background(Color.White.copy(.6f), RoundedCornerShape(1.5.dp)))
    }
}

/** Android's own page for TorchKeep's notifications. */
internal fun openNotificationSettings(c: Context) {
    runCatching {
        c.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName))
    }
}

private const val ASKED = "notify_ask_seen"
internal fun notifyAsked(c: Context) = c.getSharedPreferences("ui", Context.MODE_PRIVATE).getBoolean(ASKED, false)

/** Says what the notification is for before Android's own permission question. Shown once. */
@Composable
internal fun NotificationAsk(open: Boolean, gift: Boolean, art: Brush, fields: List<String>, onAllow: () -> Unit, onCopyOnly: () -> Unit, onDismiss: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    fun asked() = ctx.getSharedPreferences("ui", Context.MODE_PRIVATE).edit().putBoolean(ASKED, true).apply()
    VaultDialog(
        open, onDismiss, if (gift) "Redeem without switching back" else "Pay without switching back",
        buttons = {
            SoftButton({ asked(); onCopyOnly() }, Modifier.weight(1f).height(48.dp)) { Text(if (gift) "Just copy code" else "Just copy", maxLines = 1) }
            PrimaryButton({ asked(); onAllow() }, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) { Text("Continue", maxLines = 1) }
        },
    ) {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(LocalVaultExtras.current.fill).padding(14.dp).clearAndSetSemantics {}) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TinyCard(art)
                Text("Ready to copy", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Text(if (gift) "1:30" else "1:00", Modifier.background(cs.onSurface.copy(.08f), CircleShape).padding(horizontal = 9.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
            }
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                fields.forEach { Text(it, style = MaterialTheme.typography.labelLarge) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            if (gift) "Copy buttons wait in a private notification while you're in the other app. Android will ask first."
            else "Copy buttons wait in a private notification while you're at checkout. Android will ask first.",
            color = cs.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text("It's hidden on the lock screen and clears itself.", color = cs.onSurfaceVariant)
    }
}

/** Search or filters left nothing to show. */
@Composable
internal fun NoMatch(title: String, onClear: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().padding(top = 44.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(68.dp).glass(), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SearchOff, null, Modifier.size(28.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        if (onClear != null) {
            Spacer(Modifier.height(16.dp))
            SoftButton(onClear) { Text("Show all") }
        }
    }
}
