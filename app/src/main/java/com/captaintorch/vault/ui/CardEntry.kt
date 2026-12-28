@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.captaintorch.vault.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.captaintorch.vault.data.BankBrands
import com.captaintorch.vault.data.CardCatalog
import com.captaintorch.vault.data.CardDesigns
import com.captaintorch.vault.data.CreditCard
import com.captaintorch.vault.data.Network

enum class CardInput { TAP, CAMERA, GALLERY, PASTE, MANUAL }

@Composable
internal fun EntrySheet(title: String, dismiss: () -> Unit, body: @Composable ColumnScope.() -> Unit) {
    // A modal has a separate window. Keep its glass independent of the vault behind it.
    ModalBottomSheet(
        onDismissRequest = dismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), dragHandle = null,
    ) {
        CompositionLocalProvider(LocalGlassSource provides null) {
            Column(Modifier.fillMaxWidth().aurora().padding(horizontal = 20.dp).padding(bottom = 20.dp)) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp)
                    .size(38.dp, 4.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    IconButton(onClick = dismiss) { Icon(Icons.Rounded.Close, "Close") }
                }
                Spacer(Modifier.height(12.dp))
                body()
            }
        }
    }
}

@Composable
internal fun CaptureSheet(dismiss: () -> Unit, editing: Boolean = false, choose: (CardInput) -> Unit) {
    var scanning by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    fun pick(method: CardInput) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        choose(method)
    }
    EntrySheet(if (scanning) "Scan card" else if (editing) "Autofill" else "Add bank card", dismiss) {
        AnimatedContent(scanning, label = "Photo options") { scan ->
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (scan) {
                    ScanGuide()
                    Method(Icons.Rounded.PhotoCamera, "Take a photo", "Keep all four corners in the frame") { pick(CardInput.CAMERA) }
                    Method(Icons.Rounded.PhotoLibrary, "Choose from gallery", "Select a photo of your card") { pick(CardInput.GALLERY) }
                    TextButton(onClick = { scanning = false }, Modifier.align(Alignment.CenterHorizontally)) { Text(if (editing) "Other ways" else "Other ways to add") }
                } else {
                    Method(Icons.Rounded.Nfc, "Tap card", "Hold a contactless card to your phone") { pick(CardInput.TAP) }
                    Method(Icons.Rounded.DocumentScanner, "Scan card", "Use the camera or a saved photo") { scanning = true }
                    Method(Icons.Rounded.ContentPaste, "Paste details", "Fill from the clipboard") { pick(CardInput.PASTE) }
                    if (!editing) Method(Icons.Rounded.Keyboard, "Enter manually", "Only the card number is required") { pick(CardInput.MANUAL) }
                }
            }
        }
    }
}

@Composable
internal fun Method(icon: ImageVector, title: String, detail: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().pressable(onClick = click).glass(RoundedCornerShape(22.dp)).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primary, CircleShape), Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimary)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
    }
}

@Composable
private fun ScanGuide() {
    val motion = rememberInfiniteTransition(label = "Scanner")
    val y by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "Scan line")
    Box(Modifier.fillMaxWidth().height(154.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF171717)), Alignment.Center) {
        Box(Modifier.width(200.dp).aspectRatio(CARD_RATIO).clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color.DarkGray, Color.Black))).foil()
            .border(1.dp, Color.LightGray, RoundedCornerShape(14.dp)).padding(18.dp)) {
            Icon(Icons.Rounded.Contactless, null, Modifier.align(Alignment.TopEnd), Color.White)
            Text("••••   ••••   ••••   ••••", Modifier.align(Alignment.BottomStart), Color.White)
        }
        Canvas(Modifier.width(232.dp).height(126.dp)) {
            drawLine(Color.White, Offset(0f, y*size.height), Offset(size.width, y*size.height), 2.dp.toPx())
        }
    }
}

@Composable
internal fun EntryOption(label: String, value: String, icon: ImageVector, expanded: Boolean? = null, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(onClick = click).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val turn by animateFloatAsState(when (expanded) { null -> -90f; true -> 180f; false -> 0f }, label = "Expand")
        Icon(Icons.Rounded.ExpandMore, null, Modifier.size(20.dp).graphicsLayer { rotationZ = turn })
    }
}

@Composable
internal fun CatalogueSheet(
    banks: Boolean, bank: String, current: String, recent: List<String>,
    dismiss: () -> Unit, pick: (Suggestion) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val haptics = LocalHapticFeedback.current
    fun select(s: Suggestion) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        pick(s)
        dismiss()
    }
    val results = remember(banks, bank, query, recent) {
        if (banks) {
            val hits = BankBrands.banks(query)
            (if (query.isBlank()) (recent + hits).distinct() else hits).map { Suggestion(it) }
        } else {
            val choices = if (query.isBlank() && CardCatalog.issuerFor(bank) != null) {
                CardCatalog.cards(bank, "", Int.MAX_VALUE)
            } else {
                CardCatalog.issuers.flatMap { issuer ->
                    issuer.cards.filter { it.contains(query.trim(), true) || issuer.name.contains(query.trim(), true) }
                        .map { CardCatalog.CardHit(it, issuer.name) }
                }
            }
            choices.sortedByDescending { it.bank.equals(bank, true) }.map { Suggestion(it.card, it.bank) }
        }
    }
    EntrySheet(if (banks) "Choose bank" else "Choose card", dismiss) {
        VaultField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            placeholder = { Text(if (banks) "Search or type a bank" else "Search all cards or type a name") },
            trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Rounded.Close, "Clear search") } })
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
            if (query.isNotBlank() && results.none { it.label.equals(query.trim(), true) }) {
                item { TextButton({ select(Suggestion(query.trim())) }) { Text("Use “${query.trim()}”") } }
            }
            if (current.isNotBlank() && query.isBlank()) item {
                TextButton({ select(Suggestion("")) }) { Text("Clear selection") }
            }
            items(results) { hit ->
                val issuer = if (banks) hit.label else hit.detail.orEmpty()
                Row(Modifier.fillMaxWidth().clickable { select(hit) }.padding(vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (banks) {
                        val logo = BankBrands.forName(issuer)?.logo
                        Box(Modifier.size(40.dp).background(LocalVaultExtras.current.fill, CircleShape), Alignment.Center) {
                            if (logo == null) Text(issuer.take(1)) else BankMark(logo, !LocalVaultExtras.current.dark, false)
                        }
                    } else {
                        val design = CardDesigns.forCard(issuer, hit.label)
                        Box(Modifier.size(54.dp, 34.dp).clip(RoundedCornerShape(7.dp))
                            .background(Brush.linearGradient(listOf(design?.let { Color(it.c1) } ?: Color.DarkGray,
                                design?.let { Color(it.c2) } ?: Color.Black))).foil())
                    }
                    Column(Modifier.weight(1f)) {
                        Text(hit.label, style = MaterialTheme.typography.titleSmall)
                        if (!banks || issuer in recent) Text(if (banks) "Recent" else issuer,
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (hit.label == current && (banks || issuer == bank)) Icon(Icons.Rounded.Check, "Selected")
                }
            }
        }
    }
}

@Composable
internal fun NetworkPicker(network: Network, detected: Network, options: List<Network>, pick: (Network?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.clip(CircleShape).clickable { open = true }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (network == Network.UNKNOWN) Text("Network", style = MaterialTheme.typography.labelMedium)
            else NetworkMark(network, !LocalVaultExtras.current.dark, false, compact = true)
            Icon(Icons.Rounded.ExpandMore, "Change network", Modifier.size(18.dp))
        }
        VaultMenu(open, { open = false }) {
            DropdownMenuItem(text = { Text("Auto · ${detected.label}") }, onClick = { pick(null); open = false })
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = {
                    pick(option.takeUnless { it == detected }); open = false
                }, trailingIcon = { if (network == option) Icon(Icons.Rounded.Check, "Selected") })
            }
        }
    }
}

@Composable
internal fun EntryPreview(card: CreditCard, reverse: Boolean, cvvLength: Int) {
    val compact = WindowInsets.isImeVisible
    val turn by animateFloatAsState(if (reverse && compact) 180f else 0f, tween(420, easing = Motion.page), label = "Security code")
    val glint = remember { Animatable(-1f) }
    LaunchedEffect(card.bank, card.name) {
        glint.snapTo(0f)
        glint.animateTo(1f, tween(760))
        glint.snapTo(-1f)
    }
    val design = remember(card.bank, card.name) { CardDesigns.forCard(card.bank, card.name) }
    val ink = if (design?.isLight == true) Color.Black else Color.White
    val brush = networkGradient(card.network, true, design)
    Box(Modifier.fillMaxWidth().animateContentSize(Motion.panel()).graphicsLayer {
        rotationY = if (turn <= 90f) turn else turn - 180f
        rotationX = if (glint.value >= 0f) 5f * (1f - glint.value) else 0f
        cameraDistance = density * 16f
    }) {
        if (turn <= 90f && !compact) {
            CardTile(card, revealNumber = true, height = 194.dp, animateMarks = true, sheen = { glint.value })
        } else {
            val size = Modifier.height(if (compact) 82.dp else 194.dp)
            Column(Modifier.fillMaxWidth().then(size).clip(RoundedCornerShape(20.dp)).background(brush).foil(),
                verticalArrangement = Arrangement.Center) {
                if (turn > 90f) {
                    Box(Modifier.fillMaxWidth().height(if (compact) 16.dp else 38.dp).background(Color.Black))
                    Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp).fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(5.dp)).padding(horizontal = 12.dp, vertical = 5.dp)) {
                        Text("Security code", Modifier.weight(1f), color = Color.Black, style = MaterialTheme.typography.labelMedium)
                        Text("•".repeat(cvvLength).ifEmpty { "CVV" }, color = Color.Black, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(card.bank.ifBlank { card.type.label + " card" }, color = ink, style = MaterialTheme.typography.titleSmall,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            EntryDigits(card.number, ink)
                        }
                        NetworkMark(card.network, design?.isLight == true, true, compact = true)
                    }
                }
            }
        }
    }
}

@Composable
internal fun EntryDigits(number: String, ink: Color) {
    val formatted = Fmt.cardNumber(number).ifEmpty { "••••  ••••  ••••  ••••" }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(number) {
        progress.snapTo(0f)
        progress.animateTo(1f, Motion.std(180))
    }
    Text(formatted, Modifier.graphicsLayer {
        translationY = (1f - progress.value) * 4.dp.toPx()
        alpha = .68f + progress.value * .32f
    }, color = ink, maxLines = 1, style = MaterialTheme.typography.titleMedium,
        fontSize = if (formatted.length > 19) 14.sp else 16.sp, letterSpacing = .6.sp)
}

internal val LocalSavedDestination = compositionLocalOf<MutableState<Rect?>?> { null }

@Composable
internal fun Modifier.savedDestination(entering: Boolean): Modifier {
    val target = LocalSavedDestination.current
    if (!entering || !isModern || target == null) return this
    return onGloballyPositioned {
        target.value = Rect(it.positionInRoot(), androidx.compose.ui.geometry.Size(it.size.width.toFloat(), it.size.height.toFloat()))
    }
}

@Composable
internal fun SavedCard(card: CreditCard, target: State<Rect?>, finish: () -> Unit) {
    var center by remember { mutableStateOf(Offset.Zero) }
    val movement = remember { Animatable(0f) }
    val latestFinish by rememberUpdatedState(finish)
    LaunchedEffect(card.id) {
        movement.animateTo(1f, tween(1150, easing = LinearEasing))
        latestFinish()
    }
    Box(Modifier.fillMaxSize().clickable { finish() }, Alignment.Center) {
        Box(Modifier.matchParentSize().graphicsLayer {
            val t = movement.value
            alpha = minOf(t * 6f, (1f - t) * 3.5f, 1f)
        }.background(MaterialTheme.colorScheme.background.copy(.95f)))
        Column(Modifier.padding(horizontal = 28.dp).widthIn(max = 420.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            CardTile(card, modifier = Modifier.onGloballyPositioned {
                center = it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f)
            }.graphicsLayer {
                val t = movement.value
                val exit = Motion.page.transform(((t - .68f) / .32f).coerceIn(0f, 1f))
                val start = (1f - t * 4).coerceAtLeast(0f)
                val end = target.value
                alpha = minOf(t * 6f, (1f - t) * 14f, 1f)
                translationY = -start * 65.dp.toPx() + exit * (end?.let { it.center.y - center.y } ?: 90.dp.toPx())
                translationX = exit * (end?.let { it.center.x - center.x } ?: 0f)
                scaleX = 1f - .12f * start + exit * ((end?.width?.div(size.width) ?: .72f) - 1f)
                scaleY = 1f - .12f * start + exit * ((end?.height?.div(size.height) ?: .72f) - 1f)
                rotationX = start * 16f
            }, sheen = { (movement.value - .12f) * 2f })
            Spacer(Modifier.height(18.dp))
            Row(Modifier.graphicsLayer {
                alpha = minOf((movement.value - .18f) * 6f, (.8f - movement.value) * 8f).coerceIn(0f, 1f)
            }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.CheckCircle, null)
                Text("Card saved", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
