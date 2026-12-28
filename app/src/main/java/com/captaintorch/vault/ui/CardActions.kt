package com.captaintorch.vault.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.CreditCard
import kotlinx.coroutines.delay

@Composable
internal fun CardActions(
    modifier: Modifier, card: CreditCard, progress: () -> Float, interactive: Boolean, manage: Boolean,
    share: () -> Unit, pay: () -> Unit, pin: () -> Unit, edit: () -> Unit, delete: () -> Unit,
) {
    val ctx = LocalContext.current
    TrayActions(modifier, if (manage) 3 else 5, progress, interactive) { action ->
        if (manage) {
            action(0, if (card.pinned) "Unpin" else "Pin", Icons.Rounded.PushPin, click = pin)
            action(1, "Edit", Icons.Rounded.Edit, click = edit)
            action(2, "Delete", Icons.Rounded.DeleteOutline, click = delete)
        } else {
            action(0, "Number", Icons.Rounded.ContentCopy, copy = true) { SecureClipboard.copy(ctx, card.number, "Card number") }
            action(1, "Expiry", Icons.Rounded.CalendarMonth, card.expiryText != null, copy = true) {
                card.expiryText?.let { SecureClipboard.copy(ctx, it, "Expiry") }
            }
            action(2, "CVV", Icons.Rounded.Password, card.cvv.isNotEmpty(), copy = true) { SecureClipboard.copy(ctx, card.cvv, "CVV") }
            action(3, "Pay", Icons.Rounded.ShoppingCartCheckout, click = pay)
            action(4, "Share", Icons.Rounded.Share, click = share)
        }
    }
}

internal class TrayButtons(private val width: androidx.compose.ui.unit.Dp, private val progress: () -> Float, private val interactive: Boolean) {
    @Composable
    operator fun invoke(index: Int, label: String, icon: ImageVector, enabled: Boolean = true, copy: Boolean = false, click: () -> Unit) {
        Action(label, icon, Modifier.width(width).graphicsLayer {
            val p = ((progress() - .07f * index) / .7f).coerceIn(0f, 1f)
            alpha = p
            translationY = (1f - p) * 15.dp.toPx()
            scaleX = .8f + p * .2f
            scaleY = scaleX
        }, enabled, interactive, copy, click)
    }
}

@Composable
internal fun TrayActions(modifier: Modifier, count: Int, progress: () -> Float, interactive: Boolean, buttons: @Composable (TrayButtons) -> Unit) {
    BoxWithConstraints(modifier) {
        val width = (maxWidth / count).coerceAtLeast(if (isTight()) 64.dp else 56.dp)
        // When every button fits, a swipe that starts on them belongs to the card, so it can close the tray.
        Row(Modifier.horizontalScroll(rememberScrollState(), enabled = width * count > maxWidth + 1.dp)) {
            buttons(TrayButtons(width, progress, interactive))
        }
    }
}

@Composable
private fun Action(label: String, icon: ImageVector, modifier: Modifier, enabled: Boolean, interactive: Boolean, copy: Boolean, click: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(taps) { if (taps > 0) { done = true; delay(1250); done = false } }
    val cs = MaterialTheme.colorScheme
    val tint = shade(if (enabled) cs.primary else cs.onSurfaceVariant.copy(.5f))
    Column(modifier.then(if (enabled && interactive) Modifier.pressable(.87f, if (copy) "Copy $label" else label) {
        if (copy) taps++
        click()
    } else Modifier).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Swap(done) { Icon(if (it) Icons.Rounded.CheckCircle else icon, null, Modifier.size(21.dp), tint) }
        Spacer(Modifier.height(5.dp))
        Text(if (done) "Copied" else label, style = MaterialTheme.typography.labelSmall, maxLines = 1,
            color = if (enabled && !done) cs.onSurface else tint)
    }
}
