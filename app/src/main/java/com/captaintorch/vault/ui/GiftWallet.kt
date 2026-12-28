package com.captaintorch.vault.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.GiftBrands
import com.captaintorch.vault.data.GiftCard
import com.captaintorch.vault.data.GiftStatus
import com.captaintorch.vault.data.status
import java.time.LocalDate

@Composable
internal fun GiftSummary(total: Double, active: Int, expiring: Int, saved: Double, year: Int, pay: () -> Unit, reminders: () -> Unit) {
    Row(Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Active balance", style = MaterialTheme.typography.labelMedium)
            Text(Fmt.money(total), style = MaterialTheme.typography.headlineMedium)
            if (expiring > 0) Text("$expiring expiring within 30 days", style = MaterialTheme.typography.labelMedium)
            if (saved > 0) Text("Saved ${Fmt.money(saved)} in $year", style = MaterialTheme.typography.labelMedium)
        }
        FilledTonalButton(pay, enabled = active > 0, contentPadding = PaddingValues(horizontal = 14.dp)) {
            Icon(Icons.Rounded.Payments, null, Modifier.size(18.dp))
            Text("  Pay")
        }
        IconButton(reminders) { Icon(Icons.Rounded.NotificationsNone, "Gift card reminders") }
    }
}

@Composable
internal fun GiftOptions(view: CardView, sort: GiftSort, dismiss: () -> Unit, apply: (CardView, GiftSort) -> Unit) {
    var layout by remember { mutableStateOf(view) }
    var order by remember { mutableStateOf(sort) }
    EntrySheet("Customise gift cards", dismiss) {
        Column(Modifier.weight(1f, false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LayoutPicker(layout, VIEWS) { layout = it }
            Text("Sort by", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                GiftSort.entries.forEach { ChoicePill(order == it, it.short) { order = it } }
            }
            Text("Swipe left to copy or redeem, right to manage. Hold a card to select several.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton({ apply(layout, order) }, Modifier.fillMaxWidth()) { Text("Apply") }
    }
}

@Composable
internal fun GiftFace(card: GiftCard, modifier: Modifier = Modifier, compact: Boolean = false,
                      covered: Boolean = false, /** Only the top band shows. */ piled: Boolean = false, selected: Boolean = false, detail: Boolean = false,
                      /** Preview of a card being added: colours ease in as the brand is recognised. */
                      forming: Boolean = false) {
    val dim = card.status(LocalDate.now()) in listOf(GiftStatus.EXPIRED, GiftStatus.USED)
    val brand = card.brand.ifBlank { "Gift card" }
    val blank = forming && card.brand.isBlank()
    val baseTone = if (dim || blank) Color(0xff525459) else Color(GiftBrands.color(brand))
    val accentTone = if (dim || blank) Color.White else GiftBrands.accent(brand)?.let { Color(it) } ?: Color.White
    val base = if (forming) animateColorAsState(baseTone, Motion.std(520), label = "Brand").value else baseTone
    val accent = if (forming) animateColorAsState(accentTone, Motion.std(520), label = "Accent").value else accentTone
    val dark = lerp(base, Color.Black, if (base.luminance() > .32f) .52f else .23f)
    val shape = RoundedCornerShape(if (compact) 18.dp else 23.dp)
    // The band of a piled card ends just where the bow begins.
    val bow = animateFloatAsState(if (piled) 0f else 1f, Motion.std(180), label = "Bow")
    Box(modifier.fillMaxWidth().animateContentSize(Motion.panel()).clip(shape)) {
    Box(Modifier.matchParentSize().stillArt()
        .background(Brush.linearGradient(listOf(dark, lerp(dark, Color.Black, .33f), lerp(dark, accent, .38f))))
        .drawBehind {
            if (compact || covered) return@drawBehind
            val x = size.width * .79f
            val y = size.height * .54f
            val unit = size.width * .045f
            val foil = Brush.horizontalGradient(listOf(Color.White.copy(.06f), accent.copy(.44f), Color.White.copy(.13f)), x-unit, x+unit)
            drawLine(foil, Offset(x, 0f), Offset(x, size.height), unit * 1.8f)
            // Fades out before the balance, so the ribbon never runs through the figure.
            drawLine(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(.14f)), size.width * .42f, x),
                Offset(size.width * .42f, y), Offset(size.width, y), unit)
            for (side in listOf(-1, 1)) {
                val w = unit * side
                val loop = Path().apply {
                    moveTo(x,y)
                    cubicTo(x+w*.75f,y-unit*3.2f,x+w*3.7f,y-unit*2.6f,x+w*2.5f,y-unit*.9f)
                    quadraticTo(x+w*1.9f,y,x,y)
                }
                drawPath(loop, Color.White.copy(.72f * bow.value), style = Stroke(unit * .22f))
            }
            repeat(24) { drawCircle(Color.White.copy(.12f), unit * (3.3f + it * .21f), Offset(size.width, size.height), style = Stroke(1f)) }
        })
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = if (compact) 11.dp else 15.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Row(Modifier.fillMaxWidth().padding(end = if (detail || piled || !showCardDots()) 0.dp else 38.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selected) Icon(Icons.Rounded.CheckCircle, "Selected")
                if (card.pinned) Icon(Icons.Rounded.PushPin, "Pinned", Modifier.size(16.dp))
                Text(brand, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (piled) Text(Fmt.maskedNumber(card.cardNumber), style = MaterialTheme.typography.labelLarge)
                if (compact || covered || piled) card.balance?.let { Text(Fmt.money(it), style = MaterialTheme.typography.titleMedium) }
            }
            if (!covered) {
                if (!compact) {
                    Spacer(Modifier.height(8.dp))
                    Text(card.balance?.let(Fmt::money) ?: if (forming) "₹ ––" else "Amount not set", style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.fillMaxWidth(.65f))
                    if (card.uses.isNotEmpty() && card.amount != null) {
                        Text("of ${Fmt.money(card.amount)} · ${Fmt.money(card.spent)} spent", style = MaterialTheme.typography.labelMedium)
                        if (card.amount > 0) LinearProgressIndicator(progress = { ((card.balance ?: 0.0) / card.amount).toFloat().coerceIn(0f,1f) },
                            modifier = Modifier.fillMaxWidth(.6f), color = Color.White, trackColor = Color.White.copy(.2f))
                    }
                    Spacer(Modifier.height(17.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (forming) EntryDigits(card.cardNumber, Color.White)
                    else Text(Fmt.maskedNumber(card.cardNumber), style = MaterialTheme.typography.labelLarge)
                    if (!forming || card.expiry != null) StatusText(card, ink = Color.White)
                }
                if (!compact && !detail && card.notes.isNotBlank()) Text(card.notes, style = MaterialTheme.typography.bodySmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    }
}

@Composable
internal fun GiftActions(modifier: Modifier, card: GiftCard, progress: () -> Float, allow: Boolean, manage: Boolean,
                         redeem: () -> Unit, pin: () -> Unit, used: () -> Unit, edit: () -> Unit, delete: () -> Unit) {
    val context = LocalContext.current
    TrayActions(modifier, if (manage) 4 else 3, progress, allow) { action ->
        if (manage) {
            action(0, if (card.pinned) "Unpin" else "Pin", Icons.Rounded.PushPin, click = pin)
            action(1, if (card.used) "Restore" else "Mark used", Icons.Rounded.DoneAll, click = used)
            action(2, "Edit", Icons.Rounded.Edit, click = edit)
            action(3, "Delete", Icons.Rounded.DeleteOutline, click = delete)
        } else {
            action(0, "Code", Icons.Rounded.ContentCopy, copy = true) { SecureClipboard.copy(context, card.cardNumber, "Code") }
            action(1, "PIN", Icons.Rounded.Password, card.pin.isNotEmpty(), copy = true) { SecureClipboard.copy(context, card.pin, "PIN") }
            action(2, "Redeem", Icons.Rounded.Redeem, click = redeem)
        }
    }
}

enum class GiftInput { PASTE, CAMERA, GALLERY, MANUAL }

@Composable
internal fun GiftMethods(paste: () -> Unit, camera: () -> Unit, gallery: () -> Unit, manual: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Method(Icons.Rounded.ContentPaste, "Paste details", "From an email, SMS or order page", paste)
        Method(Icons.Rounded.DocumentScanner, "Scan a gift card", "Take a photo of the code or QR", camera)
        Method(Icons.Rounded.PhotoLibrary, "Choose a screenshot", "Read one or more cards from a photo", gallery)
        Method(Icons.Rounded.Keyboard, "Enter manually", "Only the code is required", manual)
    }
}

@Composable
internal fun GiftCaptureSheet(dismiss: () -> Unit, choose: (GiftInput) -> Unit) {
    val haptics = LocalHapticFeedback.current
    fun pick(method: GiftInput) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        choose(method)
    }
    EntrySheet("Add gift cards", dismiss) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            GiftMethods({ pick(GiftInput.PASTE) }, { pick(GiftInput.CAMERA) }, { pick(GiftInput.GALLERY) }, { pick(GiftInput.MANUAL) })
        }
    }
}

/** Money that rolls to its new value. Ends on the exact figure. */
@Composable
private fun RollingMoney(value: Double, style: androidx.compose.ui.text.TextStyle) {
    val shown by animateFloatAsState(value.toFloat(), Motion.std(480), label = "Balance")
    val settled = kotlin.math.abs(shown - value.toFloat()) < .5f
    Text(Fmt.money(if (settled) value else kotlin.math.round(shown).toDouble()), style = style)
}

internal fun amountInput(old: String, new: String): String {
    val clean = new.filter { it.isDigit() || it == '.' }
    val dot = clean.indexOf('.')
    val ok = if (dot < 0) clean.length <= 7 else dot <= 7 && clean.length - dot <= 3 && clean.lastIndexOf('.') == dot
    return if (ok) clean else old
}

@Composable
internal fun GiftPayContent(
    pad: PaddingValues, brands: List<Pair<String, Double>>, brand: String, onBrand: (String) -> Unit,
    amountText: String, onAmount: (String) -> Unit, available: Double, amount: Double?,
    picked: List<GiftCard>, after: List<GiftCard>, copy: () -> Unit, record: () -> Unit, used: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (amountText.isBlank() && brands.isNotEmpty()) { delay(380); runCatching { focus.requestFocus() } }
    }
    LazyColumn(Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad).imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (brands.isEmpty()) {
            item { Text("No active gift cards with a balance.", color = cs.onSurfaceVariant) }
            return@LazyColumn
        }
        item(key = "amount") {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    brands.forEach { (b, sum) -> ChoicePill(b == brand, "$b · ${Fmt.money(sum)}") { onBrand(b) } }
                }
                Spacer(Modifier.height(26.dp))
                Text("Amount to pay", style = type.labelLarge, color = cs.onSurfaceVariant)
                val big = type.displayMedium.copy(color = cs.onSurface, textAlign = TextAlign.Start,
                    fontSize = if (amountText.length > 6) 40.sp else 54.sp, lineHeight = 62.sp)
                Row(Modifier.padding(vertical = 6.dp).heightIn(min = 70.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("₹", style = big, color = if (amountText.isEmpty()) cs.onSurfaceVariant.copy(.5f) else cs.onSurface)
                    Spacer(Modifier.width(4.dp))
                    BasicTextField(amountText, { onAmount(amountInput(amountText, it)) },
                        Modifier.width(IntrinsicSize.Min).widthIn(min = 40.dp).focusRequester(focus).semantics { contentDescription = "Amount to pay in rupees" },
                        singleLine = true, textStyle = big, cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        decorationBox = { field ->
                            Box { if (amountText.isEmpty()) Text("0", style = big, color = cs.onSurfaceVariant.copy(.5f)); field() }
                        })
                }
                val short = amount != null && amount > available + .005
                Text(if (short) "${Fmt.money(amount!! - available)} more than your $brand cards hold" else "${Fmt.money(available)} available on $brand",
                    style = type.bodyMedium, color = if (short) cs.error else cs.onSurfaceVariant, textAlign = TextAlign.Center)
                TextButton({ onAmount(Fmt.amountPlain(available)) }) { Text(if (short) "Use what's there" else "Use full balance") }
            }
        }
        if (amount != null && picked.isNotEmpty()) {
            item(key = "head") {
                Column(Modifier.animateItem().padding(start = 4.dp)) {
                    Text("Using ${picked.size} card${if (picked.size == 1) "" else "s"}", style = type.titleMedium)
                    Text("Soonest-expiring first, so nothing runs out unused.", style = type.bodySmall, color = cs.onSurfaceVariant)
                }
            }
            items(picked, key = { it.id }) { card ->
                val left = after.find { it.id == card.id }?.balance ?: 0.0
                val take = (card.balance ?: 0.0) - left
                Panel(Modifier.animateItem().fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BrandTile(card.brand, 40.dp)
                        Column(Modifier.weight(1f)) {
                            Text(Fmt.maskedNumber(card.cardNumber), style = type.titleSmall)
                            StatusText(card)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            RollingMoney(take, type.titleLarge)
                            Text("${Fmt.money(left)} left", style = type.labelMedium, color = cs.onSurfaceVariant)
                        }
                    }
                    val part by animateFloatAsState((left / (card.balance?.takeIf { it > 0 } ?: 1.0)).toFloat().coerceIn(0f, 1f), Motion.std(480), label = "Left")
                    Box(Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp).fillMaxWidth().height(5.dp)
                        .clip(RoundedCornerShape(3.dp)).background(LocalVaultExtras.current.fillStrong).drawBehind {
                            drawRoundRect(cs.primary, size = size.copy(width = size.width * part),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
                        })
                }
            }
            item(key = "actions") {
                Column(Modifier.animateItem().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(copy, Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                        Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp))
                        Text("  Copy ${picked.size} code${if (picked.size == 1) "" else "s"} with PINs")
                    }
                    val spend = picked.sumOf { it.balance ?: 0.0 } - after.sumOf { it.balance ?: 0.0 }
                    SoftButton(record, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Record ${Fmt.money(spend)} spent") }
                    TextButton(used, Modifier.fillMaxWidth()) { Text("Moved to an account? Mark as used") }
                }
            }
        }
    }
}
