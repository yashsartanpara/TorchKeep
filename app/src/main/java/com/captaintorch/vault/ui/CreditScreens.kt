@file:OptIn(ExperimentalMaterial3Api::class)

package com.captaintorch.vault.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.animation.animateColorAsState
import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.outlined.PushPin
import java.time.LocalDate
import androidx.compose.foundation.Canvas
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import com.captaintorch.vault.data.CardDesign
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.FileProvider
import com.captaintorch.vault.parse.CardScanner
import java.io.File
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.captaintorch.vault.data.BankBrands
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Checkbox
import com.captaintorch.vault.data.CardFilter
import com.captaintorch.vault.data.CardType
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import com.captaintorch.vault.parse.CardTextParser
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Share
import kotlin.math.roundToInt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.layout
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.unit.sp
import com.captaintorch.vault.data.BinTable
import com.captaintorch.vault.diag.ErrorLog
import com.captaintorch.vault.data.CardCatalog
import com.captaintorch.vault.data.CardDesigns
import com.captaintorch.vault.data.CreditCard
import com.captaintorch.vault.data.Network
import com.captaintorch.vault.data.luhnValid
import kotlinx.coroutines.delay
import android.widget.Toast
import com.captaintorch.vault.pay.PaySession
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive

private const val REVEAL_MS = 20_000L
const val CARD_RATIO = 1.586f

@Composable
internal fun networkGradient(n: Network, animate: Boolean = false, design: CardDesign? = null): Brush {
    val base = design ?: when (n) {
        Network.VISA -> CardDesign(0xFF1A2B5C, 0xFF2E4A7A)
        Network.MASTERCARD -> CardDesign(0xFF2B2B2B, 0xFF5A3A1A)
        Network.RUPAY -> CardDesign(0xFF103D3A, 0xFF1E6B4F)
        Network.AMEX -> CardDesign(0xFF1C4E6B, 0xFF3C8DAD)
        Network.DINERS -> CardDesign(0xFF2A2F3A, 0xFF4F5A6E)
        else -> if (isModern && n == Network.UNKNOWN) CardDesign(0xFF505050, 0xFF101010)
            else CardDesign(0xFF2E4A7A, 0xFFEA580C)
    }
    val start = if (animate) animateColorAsState(Color(base.c1), Motion.std(460), label = "Issuer").value else Color(base.c1)
    val end = if (animate) animateColorAsState(Color(base.c2), Motion.std(460), label = "Finish").value else Color(base.c2)
    return Brush.linearGradient(listOf(start, end))
}

/** Height of a bank card on the wallet. */
@Composable
private fun walletTileHeight(): Dp = (LocalConfiguration.current.screenWidthDp.dp - 32.dp) * 0.86f / CARD_RATIO

@Composable
fun CardTile(
    card: CreditCard,
    revealNumber: Boolean = false,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    animateMarks: Boolean = false,
    /** 0 = only the header band shows, 1 = the whole card. Read while placing and drawing, so opening out rebuilds nothing. */
    stackReveal: () -> Float = { 1f },
    actionsInset: Boolean = false,
    /** Shine sweep progress 0..1 (read at draw time); anything else = no shine. */
    sheen: (() -> Float)? = null,
) {
    val shape = RoundedCornerShape(if (isModern) 24.dp else 18.dp)
    val design = remember(card.bank, card.name) { CardDesigns.forCard(card.bank, card.name) }
    val face = networkGradient(card.network, isModern && animateMarks, design)
    val fg = if (design?.isLight == true) Color(0xFF1C1D21) else Color.White
    val reveal by rememberUpdatedState(stackReveal)
    val mostlyHidden by remember { derivedStateOf { reveal() < .5f } }
    val whole by remember { derivedStateOf { reveal() >= 1f } }
    val markPlace = remember { Alignment { size, space, direction -> BiasAlignment(1f, 2f * reveal() - 1f).align(size, space, direction) } }
    Box(
        modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier.aspectRatio(CARD_RATIO))
            .shadow(2.dp, shape)
            .clip(shape)
            .background(face)
            .then(
                if (sheen == null) Modifier else Modifier.drawWithContent {
                    drawContent()
                    val p = sheen()
                    if (p in 0f..1f) {
                        val w = size.width
                        val x = -0.6f * w + p * 1.9f * w
                        drawRect(
                            Brush.linearGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.38f), Color.Transparent),
                                start = Offset(x, 0f), end = Offset(x + w * 0.4f, size.height),
                            ),
                        )
                    }
                },
            ),
    ) {
        if (isModern) {
            Box(Modifier.matchParentSize().stillArt().foil())
            if (isPremiumCard(card.name)) Box(Modifier.matchParentSize().metal())
        } else CardDecor(Modifier.fillMaxSize(), accent = design?.accent?.let { Color(it) }, light = fg != Color.White)
        val number = if (isModern && animateMarks && card.number.isEmpty()) "••••  ••••  ••••  ••••" else if (revealNumber) Fmt.cardNumber(card.number) else "••••  ${card.last4}"
        val inset = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)
        val lightBank = design != null && CardDesign.luminance(design.c1) > 0.3
        val lightNetwork = design != null && CardDesign.luminance(if (mostlyHidden) design.c1 else design.c2) > 0.25
        CapTextScale(1.1f) { Column(inset) {
            Row(Modifier.heightIn(min = 28.dp).padding(end = if (actionsInset) 36.dp else 0.dp), verticalAlignment = Alignment.CenterVertically) {
                // An Amex card already shows the Amex mark bottom-right, so it doesn't repeat it here
                val bankLogo = remember(card.bank, card.network) {
                    BankBrands.forName(card.bank)?.takeUnless { it.name == "American Express" && card.network == Network.AMEX }?.logo
                }
                if (animateMarks || bankLogo != null) {
                    BankMark(bankLogo, lightBank, animateMarks)
                }
                Column(Modifier.weight(1f)) {
                    if (isModern && animateMarks && card.bank.isBlank()) {
                        Text("Bank name", color = fg.copy(.8f), style = MaterialTheme.typography.titleSmall)
                    } else if (card.bank.isNotBlank()) {
                        Text(card.bank, color = fg, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (card.name.isNotBlank()) {
                        Text(card.name, color = fg.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (!whole) {
                    Text(
                        "•• ${card.last4}", color = fg, style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, modifier = Modifier.padding(start = 6.dp).graphicsLayer { alpha = 1f - reveal() },
                    )
                    if (card.network != Network.UNKNOWN) Spacer(Modifier.width(64.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChipGlyph()
                Spacer(Modifier.width(10.dp))
                ContactlessGlyph(fg)
                Spacer(Modifier.width(8.dp))
                Text(card.type.label.uppercase(), color = fg, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.weight(1f))
                card.expiryText?.let {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            if (card.isExpired) "EXPIRED" else "VALID THRU",
                            color = if (card.isExpired) (if (fg == Color.White) Color(0xFFFFB4A8) else Color(0xFFB3261E)) else fg.copy(alpha = 0.7f), fontSize = 9.sp, lineHeight = 11.sp,
                        )
                        Text(it, color = fg, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            if (isModern && animateMarks) EntryDigits(card.number, fg) else Text(
                number, color = fg, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                fontSize = 17.sp, letterSpacing = 1.4.sp, maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().heightIn(min = 30.dp).padding(end = if (card.network == Network.UNKNOWN) 0.dp else 66.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    card.holder.uppercase().ifBlank { " " }, color = fg.copy(alpha = 0.92f),
                    letterSpacing = 1.sp, style = MaterialTheme.typography.bodyMedium, lineHeight = 17.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        } }
        // A collapsed wallet card exposes only its header. Follow the existing expansion spring.
        if (animateMarks || card.network != Network.UNKNOWN) {
            // Fade while crossing the expiry and number, keeping static cards layer-free.
            val placement = if (whole) inset else inset.graphicsLayer {
                alpha = ((kotlin.math.abs(reveal() - 0.5f) - 0.30f) * 5f).coerceIn(0f, 1f)
            }
            Box(placement.padding(end = if (actionsInset && mostlyHidden) 36.dp else 0.dp), contentAlignment = markPlace) {
                NetworkMark(card.network, lightNetwork, animateMarks)
            }
        }
    }
}

/** Faint rings and a sheen so plain gradients feel like a real card. */
@Composable
private fun CardDecor(modifier: Modifier, accent: Color? = null, light: Boolean = false) {
    val ink = if (light) Color.Black else Color.White
    Canvas(modifier) {
        accent?.let {
            val center = Offset(size.width * 0.8f, size.height * 0.42f)
            drawCircle(
                Brush.radialGradient(listOf(it.copy(alpha = 0.75f), it.copy(alpha = 0.25f), Color.Transparent), center = center, radius = size.width * 0.62f),
                radius = size.width * 0.62f, center = center,
            )
        }
        val c = Offset(size.width * 1.02f, size.height * 1.08f)
        listOf(0.34f, 0.52f, 0.70f, 0.88f).forEachIndexed { i, r ->
            drawCircle(ink.copy(alpha = (if (light) 0.05f else 0.07f) - i * 0.01f), radius = size.width * r, center = c, style = Stroke(size.width * 0.035f))
        }
        drawRect(
            Brush.linearGradient(
                0f to Color.White.copy(alpha = if (light) 0.35f else 0.13f), 0.45f to Color.Transparent,
                start = Offset.Zero, end = Offset(size.width, size.height),
            ),
        )
    }
}

@Composable
private fun ChipGlyph() {
    Canvas(Modifier.width(36.dp).height(26.dp)) {
        val r = CornerRadius(size.height * 0.2f)
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFFF1D98A), Color(0xFFC9A04A), Color(0xFFE8C66E))), cornerRadius = r)
        val line = Color(0xFF8A6A26).copy(alpha = 0.7f)
        val w = 1.2.dp.toPx()
        drawLine(line, Offset(0f, size.height / 2), Offset(size.width * 0.32f, size.height / 2), w)
        drawLine(line, Offset(size.width * 0.68f, size.height / 2), Offset(size.width, size.height / 2), w)
        drawLine(line, Offset(size.width * 0.32f, 0f), Offset(size.width * 0.32f, size.height), w)
        drawLine(line, Offset(size.width * 0.68f, 0f), Offset(size.width * 0.68f, size.height), w)
        drawRoundRect(
            line, Offset(size.width * 0.32f, size.height * 0.28f), Size(size.width * 0.36f, size.height * 0.44f),
            CornerRadius(size.height * 0.1f), style = Stroke(w),
        )
    }
}

@Composable
private fun ContactlessGlyph(color: Color = Color.White) {
    Canvas(Modifier.size(20.dp)) {
        val w = 2.dp.toPx()
        for (i in 0..3) {
            val rad = size.width * (0.16f + i * 0.17f)
            drawArc(
                color.copy(alpha = 0.85f), -40f, 80f, false,
                topLeft = Offset(size.width * 0.1f - rad, size.height / 2 - rad), size = Size(rad * 2, rad * 2),
                style = Stroke(w, cap = StrokeCap.Round),
            )
        }
    }
}

/** Card list layouts: full cards, overlapping wallet stack, or one-line rows. */
enum class CardView { CARDS, STACK, COMPACT }

enum class CardSort(val label: String, val short: String) {
    CUSTOM("My order (hold a card and drag)", "My order"),
    BANK("Bank", "Bank"), RECENT("Recently added", "Recent"), EXPIRY("Expiry, soonest", "Expiry"), DUE("Due date, soonest", "Due date"),
}

private fun dueLabel(card: CreditCard, today: LocalDate = LocalDate.now()): String? {
    val due = card.nextDue(today) ?: return null
    val days = java.time.temporal.ChronoUnit.DAYS.between(today, due)
    return when (days) {
        0L -> "Due today"
        1L -> "Due tomorrow"
        in 2..9 -> "Due in $days days"
        else -> "Due ${due.format(java.time.format.DateTimeFormatter.ofPattern("d MMM"))}"
    }
}

@Composable
fun CreditListContent(
    cards: List<CreditCard>,
    pad: PaddingValues,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onTogglePin: (CreditCard) -> Unit,
    onExternalLaunch: () -> Unit,
    onReorder: (List<String>) -> Unit = {},
    /** A card that was just added: it flies into its place, then the value is cleared. */
    newCardId: String? = null,
    onNewCardShown: () -> Unit = {},
) {
    val active = LocalVaultActive.current && LocalWalletMotion.current
    var deleteId by remember { mutableStateOf<String?>(null) }
    val deleting = cards.find { it.id == deleteId }
    if (active && deleting != null) {
        VaultDialog(true, { deleteId = null }, "Delete this card?",
            buttons = {
                TextButton({ deleteId = null }) { Text("Cancel") }
                PrimaryButton({ deleteId = null; onDelete(deleting.id) }, danger = true) { Text("Delete") }
            },
        ) { Text("${deleting.title} ending ${deleting.last4} will be removed from this phone.") }
    }
    var shareId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(active) { if (!active) { deleteId = null; shareId = null } }
    shareId?.let { id ->
        cards.find { it.id == id }?.let { card ->
            CardShareDialog(card, onExternalLaunch, copyByDefault = false) { shareId = null }
        }
    }
    // Old layout: 16dp list padding + 86% of the rest, so each side gap was 16 + 7% of (W - 32).
    // Now the gap is half that, while the tile keeps its old height.
    val screenW = LocalConfiguration.current.screenWidthDp.dp
    val oldW = (screenW - 32.dp) * 0.86f
    val tileHeight = walletTileHeight()
    val tileWidth = screenW - (screenW - oldW) / 2
    val listState = rememberLazyListState()
    val entrance = rememberListEntrance(start = cards.isNotEmpty())
    val underDock = isModern && cards.isNotEmpty()
    Box(Modifier.fillMaxSize().padding(if (underDock) pad.withoutBottom() else pad)) {
        if (cards.isEmpty() && isModern) {
            EmptyWallet(false, onAdd)
        } else if (cards.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.CreditCard, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Text("No bank cards yet", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Save card number, expiry and CVV. Everything stays encrypted on this phone.",
                    textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            val ctx = LocalContext.current
            val modern = isModern
            val look = LocalAppearance.current
            var view by remember(modern) { mutableStateOf(if (modern) look.glassView else UiPrefs.cardView(ctx)) }
            fun setView(v: CardView) {
                view = v
                if (modern) look.pickGlassView(v) else UiPrefs.setCardView(ctx, v)
            }
            val compact = view == CardView.COMPACT
            val stack = view == CardView.STACK
            // Stack view: the one card opened out of the pile (others show only their top band).
            var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
            val dens = LocalDensity.current
            val peekPx = with(dens) { STACK_PEEK.toPx() }
            val tuckPx = with(dens) { 14.dp.toPx() }
            var sort by remember(modern) { mutableStateOf(if (modern) look.glassSort else UiPrefs.cardSort(ctx)) }
            fun chooseSort(value: CardSort) {
                sort = value
                if (modern) look.pickGlassSort(value) else UiPrefs.setCardSort(ctx, value)
            }
            val pile = remember(listState) { CardPile(listState) }
            var tray by remember { mutableStateOf<OpenTray?>(null) }
            var options by remember { mutableStateOf(false) }
            var searching by remember { mutableStateOf(false) }
            val focus = LocalFocusManager.current
            var sortMenu by remember { mutableStateOf(false) }
            // Bank filter: banks present in the saved cards, aliases folded together (HDFC = HDFC Bank)
            fun bankOf(c: CreditCard) = CardCatalog.issuerFor(c.bank)?.name ?: c.bank.trim().ifBlank { "No bank" }
            val banks = remember(cards) { cards.groupingBy(::bankOf).eachCount().toList().sortedBy { it.first.lowercase() } }
            var bankFilter by rememberSaveable { mutableStateOf<String?>(null) }
            if (bankFilter != null && banks.none { it.first == bankFilter }) bankFilter = null
            var collapsed by rememberSaveable { mutableStateOf(listOf<String>()) }
            // Keep queries and holder names out of Android saved state.
            var query by remember { mutableStateOf("") }
            var typeFilter by remember { mutableStateOf<CardType?>(null) }
            var holderFilter by remember { mutableStateOf<String?>(null) }
            val holders = remember(cards) {
                cards.map { it.holder.trim() }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
            }
            LaunchedEffect(holders) {
                if (holders.none { it.equals(holderFilter, ignoreCase = true) }) holderFilter = null
            }
            val filter = remember(query, typeFilter, holderFilter, bankFilter) {
                CardFilter(query, typeFilter, holderFilter, bankFilter)
            }

            val scope = rememberCoroutineScope()
            fun closeSearch() { focus.clearFocus(); searching = false; query = "" }
            BackHandler(active && modern && (tray != null || searching)) {
                if (tray != null) tray = null else closeSearch()
            }
            val userScrolling by listState.interactionSource.collectIsDraggedAsState()
            LaunchedEffect(userScrolling) { if (userScrolling) tray = null }
            LaunchedEffect(active, modern, view, filter, sort) {
                tray = null
                if (!active || !modern) options = false
            }
            if (modern && active && options) {
                WalletOptions(view, VIEWS, sort, banks, bankFilter, holders, holderFilter, { options = false }) { v, s, b, h ->
                    setView(v)
                    chooseSort(s)
                    bankFilter = b
                    holderFilter = h
                    options = false
                    expandedId = null
                    scope.launch { listState.scrollToItem(0) }
                }
            }
            val haptics = LocalHapticFeedback.current
            val reorder = remember { CardReorder(listState, scope) }
            reorder.onMove = { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
            // The saved order clears once the vault holds it (no flash of the old order).
            LaunchedEffect(cards) { if (reorder.draggingId == null) reorder.order = null }

            val today = LocalDate.now()
            val position = (reorder.order ?: cards.map { it.id }).withIndex().associate { (i, id) -> id to i }
            val comparator: Comparator<CreditCard> = when (sort) {
                CardSort.CUSTOM -> compareBy { position[it.id] ?: Int.MAX_VALUE }
                CardSort.BANK -> compareBy({ bankOf(it).lowercase() }, { it.name.lowercase() })
                CardSort.RECENT -> compareByDescending { it.addedAt }
                CardSort.EXPIRY -> compareBy(nullsLast(naturalOrder<Int>())) { c -> c.expYear?.let { y -> y * 12 + (c.expMonth ?: 12) } }
                CardSort.DUE -> compareBy(nullsLast(naturalOrder<LocalDate>())) { it.nextDue(today) }
            }
            val shown = cards.filter { filter.matches(it, bankOf(it)) }.sortedWith(comparator)
            val pinned = shown.filter { it.pinned }
            val rest = shown.filterNot { it.pinned }
            // A stack is one pile: splitting it by bank would leave single cards that never overlap.
            val grouped = !modern && sort == CardSort.BANK && banks.size >= 2 && !stack &&
                bankFilter == null && query.isBlank() && typeFilter == null && holderFilter == null
            val pinnedIds = pinned.map { it.id }.toSet()
            reorder.sections = listOf(pinned.map { it.id }, rest.map { it.id })
            reorder.keyOf = { id -> if (id in pinnedIds) "p-$id" else id }
            reorder.sortedIds = cards.sortedWith(comparator).map { it.id }
            // The floating dock covers the bottom of the viewport. Make room for the open tray,
            // including a compact row or stack band that is still expanding.
            LaunchedEffect(tray, pad.calculateBottomPadding()) {
                val id = tray?.id ?: return@LaunchedEffect
                focus.clearFocus()
                val key = reorder.keyOf(id)
                withFrameNanos { }
                val viewport = listState.layoutInfo
                val item = viewport.visibleItemsInfo.firstOrNull { it.key == key } ?: return@LaunchedEffect
                val bottom = viewport.viewportEndOffset - with(dens) { (pad.calculateBottomPadding() + 8.dp).toPx() }
                val height = with(dens) { if (compact) 156.dp.toPx() else tileHeight.toPx() }
                val delta = trayScroll(item.offset.toFloat(), height, bottom)
                if (delta != 0f) listState.animateScrollBy(delta, Motion.std(300))
            }
            val currentCards by rememberUpdatedState(cards)
            val onReorderNow by rememberUpdatedState(onReorder)

            fun startDrag(id: String) {
                tray = null
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                // Start from what is on screen, so nothing jumps when the sort switches to My order.
                val base = reorder.sortedIds
                if (sort != CardSort.CUSTOM) { chooseSort(CardSort.CUSTOM) }
                reorder.start(id, base, pile.shift(reorder.keyOf(id)))
            }
            fun endDrag() {
                val o = reorder.end() ?: return
                if (o != currentCards.map { it.id }) onReorderNow(o) else reorder.order = null
            }

            // New card: open its section, scroll to it, fly it in from below with a tilt, then a shine.
            // Starts at 0 so the new card is hidden from its very first frame until it flies in.
            val enter = remember { Animatable(0f) }
            val shine = remember { Animatable(-1f) }
            var animatedFor by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(newCardId) {
                val id = newCardId ?: return@LaunchedEffect
                val card = cards.find { it.id == id }
                if (card == null) { onNewCardShown(); return@LaunchedEffect }
                if (modern) { closeSearch(); expandedId = id; tray = null }
                if (bankFilter != null && bankOf(card) != bankFilter) bankFilter = null
                query = ""
                typeFilter = null
                holderFilter = null
                collapsed = collapsed - bankOf(card)
                enter.snapTo(0f)
                withFrameNanos { }
                val key = reorder.keyOf(id)
                val idx = reorder.lazyKeys.indexOf(key)
                val visible = listState.layoutInfo.visibleItemsInfo.find { it.key == key }
                val end = listState.layoutInfo.viewportEndOffset
                if (idx >= 0 && (visible == null || visible.offset < 0 || visible.offset + visible.size > end)) {
                    listState.scrollToItem((idx - 1).coerceAtLeast(0))
                }
                delay(240) // the form has slid away by now
                enter.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 170f))
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                shine.snapTo(0f)
                shine.animateTo(1f, tween(650))
                shine.snapTo(-1f)
                animatedFor = id
                enter.snapTo(0f)
                onNewCardShown()
            }

            reorder.lazyKeys = buildList {
                add("search")
                if (!modern) add("view-toggle")
                if (pinned.isNotEmpty()) { add("h-pinned"); pinned.forEach { add("p-${it.id}") } }
                if (grouped) {
                    rest.groupBy(::bankOf).toSortedMap(String.CASE_INSENSITIVE_ORDER).forEach { (b, list) ->
                        add("h-$b"); if (b !in collapsed) list.forEach { add(it.id) }
                    }
                } else {
                    if (pinned.isNotEmpty() && rest.isNotEmpty()) add("h-others")
                    rest.forEach { add(it.id) }
                }
            }

            val entranceOrder = (pinned + rest).withIndex().associate { (i, c) -> c.id to i }
            val pileCards = remember(reorder.lazyKeys, pinned, rest) {
                val byKey = pinned.associateBy { "p-${it.id}" } + rest.associateBy { it.id }
                reorder.lazyKeys.mapNotNull { k -> byKey[k]?.let { k to it } }
            }
            val pileKeys = remember(pileCards) { pileCards.map { it.first } }
            val arrivals = rememberArrivals(pileKeys, entrance)
            pile.Refresh(pileKeys, modern && view == CardView.CARDS, STACK_PEEK, tileHeight + 14.dp, 14.dp, moving = reorder.draggingId != null)
            fun bringOut(key: String) {
                val index = reorder.lazyKeys.indexOf(key)
                if (index >= 0) scope.launch { listState.animateScrollToItem(index, pile.restOffset(key)) }
            }
            PileBehind(pile, pileKeys, top = 4.dp) { i ->
                CardTile(pileCards[i].second, modifier = Modifier.pileEdges(pile, pileKeys[i], 24.dp), height = tileHeight, stackReveal = { 0f })
            }
            val startDragNow by rememberUpdatedState(::startDrag)
            val endDragNow by rememberUpdatedState(::endDrag)
            LazyColumn(
                state = listState,
                // The list scrolls itself while a card is lifted (edge auto-scroll); fingers don't.
                userScrollEnabled = reorder.draggingId == null,
                // Hold-and-drag is tracked on the list, not on the card: the card moves and is shifted on
                // screen while dragged, so finger positions measured on it jump and the grip was lost.
                modifier = Modifier.pointerInput(tray) {
                    if (tray != null) detectTapGestures { tray = null }
                    // Cards deep in the pile are no longer in the list, so their bands are tapped here.
                    else if (modern) detectTapGestures { at -> pile.bandAt(at.y - 4.dp.toPx())?.let(::bringOut) }
                }.pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { pos ->
                            val band = pile.bandAt(pos.y - 4.dp.toPx())
                            if (band == null) reorder.idAt(pos.y)?.let { startDragNow(it) }
                            else if (listState.layoutInfo.visibleItemsInfo.any { it.key == band }) startDragNow(band.removePrefix("p-"))
                        },
                        onDrag = { change, amount ->
                            if (reorder.draggingId != null) { change.consume(); reorder.drag(amount.y) }
                        },
                        onDragEnd = { endDragNow() },
                        onDragCancel = { endDragNow() },
                    )
                },
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = if (underDock) pad.calculateBottomPadding() + 24.dp else 96.dp),
                verticalArrangement = Arrangement.spacedBy(if (stack) 0.dp else if (modern) 14.dp else if (compact) 8.dp else 10.dp),
            ) {
                item(key = "search") {
                    if (modern) {
                        WalletControls(shown.size, cards.size, query, { query = it }, searching,
                            onSearch = { show ->
                                tray = null
                                if (show) searching = true else closeSearch()
                            },
                            type = typeFilter, onType = { typeFilter = it; tray = null },
                            filters = listOfNotNull(bankFilter, holderFilter).size,
                            onClearFilters = { bankFilter = null; holderFilter = null },
                            onOptions = { focus.clearFocus(); tray = null; look.dismissSwipeHint(); options = true },
                        )
                        if (stack) Spacer(Modifier.height(14.dp))
                    } else VaultField(
                        query, { query = it.take(40) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        placeholder = { Text("Bank, card, holder or last 4", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Clear search") }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    )
                }
                if (!modern) item(key = "view-toggle") {
                    var holderMenu by remember { mutableStateOf(false) }
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ChoicePill(typeFilter == null, "All") { typeFilter = null }
                        CardType.entries.forEach { type ->
                            ChoicePill(typeFilter == type, type.label) { typeFilter = type }
                        }
                        if (holders.any { it.isNotBlank() }) Box {
                            ChoicePill(holderFilter != null, holderFilter?.ifBlank { "No name" } ?: "Holder ▾") {
                                holderMenu = true
                            }
                            VaultMenu(holderMenu, { holderMenu = false }) {
                                MenuHeader("Cardholder")
                                (listOf<String?>(null) + holders).forEach { name ->
                                    DropdownMenuItem(
                                        text = { Text(name?.ifBlank { "No name" } ?: "All holders") },
                                        trailingIcon = { if (holderFilter.equals(name, true)) Icon(Icons.Rounded.Check, null) },
                                        onClick = { holderFilter = name; holderMenu = false },
                                    )
                                }
                            }
                        }
                    }
                    var bankMenu by remember { mutableStateOf(false) }
                    val groupNames = if (grouped) rest.map(::bankOf).distinct() else emptyList()
                    // One row: sort, bank filter and collapse all as icons on the left, views on the right.
                    // The menus spell out the choices when opened.
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (stack) 6.dp else 0.dp, bottom = if (stack) 6.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box {
                            ToolbarIconButton(Icons.AutoMirrored.Rounded.Sort, "Sort: ${sort.label}") { sortMenu = true }
                            VaultMenu(sortMenu, { sortMenu = false }) {
                                MenuHeader("Sort by")
                                CardSort.entries.forEach { o ->
                                    DropdownMenuItem(
                                        text = { Text(o.label) },
                                        trailingIcon = { if (o == sort) Icon(Icons.Rounded.Check, null) },
                                        onClick = { chooseSort(o); sortMenu = false },
                                    )
                                }
                            }
                        }
                        if (banks.size >= 2) Box {
                            ToolbarIconButton(
                                Icons.Rounded.FilterList, "Filter: ${bankFilter ?: "All banks"}", highlighted = bankFilter != null,
                            ) { bankMenu = true }
                            VaultMenu(bankMenu, { bankMenu = false }) {
                                MenuHeader("Show cards from")
                                DropdownMenuItem(
                                    text = { Text("All banks (${cards.size})") },
                                    trailingIcon = { if (bankFilter == null) Icon(Icons.Rounded.Check, null) },
                                    onClick = { bankFilter = null; bankMenu = false },
                                )
                                banks.forEach { (b, n) ->
                                    DropdownMenuItem(
                                        text = { Text("$b ($n)") },
                                        trailingIcon = { if (bankFilter == b) Icon(Icons.Rounded.Check, null) },
                                        onClick = { bankFilter = b; bankMenu = false },
                                    )
                                }
                            }
                        }
                        if (groupNames.size >= 2) CollapseAllButton(
                            allCollapsed = groupNames.all { it in collapsed },
                            onCollapseAll = { collapsed = groupNames },
                            onExpandAll = { collapsed = emptyList() },
                        )
                        Spacer(Modifier.weight(1f))
                        Segmented(VIEWS, view, ::setView, Modifier.width(120.dp), height = TOOLBAR_H)
                    }
                }

                fun cardItems(list: List<CreditCard>, keyPrefix: String) {
                    val lastId = list.lastOrNull()?.id
                    items(list, key = { "$keyPrefix${it.id}" }) { c ->
                        val itemKey = "$keyPrefix${c.id}"
                        val dragging = reorder.draggingId == c.id
                        val entering = c.id == newCardId && animatedFor != c.id
                        // A hold then a drag lifts the card; the click is skipped while a card is lifted.
                        val open = {
                            if (modern) look.dismissSwipeHint()
                            if (tray != null) tray = null
                            else if (reorder.draggingId == null) onOpen(c.id)
                        }
                        // Stack view: the last card of a section always shows in full (nothing covers it).
                        val opened = c.id == expandedId
                        val under = modern && pile.isUnder(itemKey)
                        val spread = animateFloatAsState(
                            if (under) 0f else if (!stack || opened || c.id == lastId) 1f else 0f,
                            spring(dampingRatio = 0.8f, stiffness = 380f), label = "spread",
                        )
                        val reveal = remember(spread) { { spread.value.coerceIn(0f, 1f) } }
                        val order = entranceOrder.getValue(c.id)
                        // A stacked card hangs below its place in the list, and a layer that fades cuts off everything outside
                        // that place. So in the stack the card itself fades (see sizeMod), never the list item.
                        val wholeFade = modern && stack
                        val itemMod = Modifier
                            .then(if (wholeFade) Modifier else Modifier.enterIn(entrance, order))
                            .then(
                                if (dragging) Modifier.zIndex(1f).graphicsLayer {
                                    translationY = reorder.offset
                                    scaleX = 1.04f; scaleY = 1.04f
                                } else if (wholeFade) Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null) else Modifier.animateItem(),
                            )
                            .then(
                                if (entering) Modifier.graphicsLayer {
                                    val p = enter.value
                                    translationY = (1f - p) * size.height * 2.4f
                                    rotationX = (1f - p) * 62f
                                    val sc = 0.8f + 0.2f * p
                                    scaleX = sc; scaleY = sc
                                    alpha = (p * 2.5f).coerceIn(0f, 1f)
                                    cameraDistance = 14f * density
                                    transformOrigin = TransformOrigin(0.5f, 0f)
                                } else Modifier,
                            )
                            .then(
                                // Card view: a card leaving the top stays put, shrinks and tucks under the next one.
                                if (modern) { if (entering || dragging) Modifier else Modifier.piled(pile, itemKey) }
                                else if (view == CardView.CARDS && reorder.draggingId == null && !entering) Modifier.graphicsLayer {
                                    val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }
                                    if (info != null && info.offset < 0 && info.size > 0) {
                                        val d = -info.offset.toFloat()
                                        val p = (d / info.size).coerceIn(0f, 1f)
                                        translationY = d - p * tuckPx
                                        val sc = 1f - 0.08f * p
                                        scaleX = sc; scaleY = sc
                                        alpha = 1f - p
                                        transformOrigin = TransformOrigin(0.5f, 0f)
                                    }
                                } else Modifier,
                            )
                        if (modern) {
                            val covered = stack && !opened && c.id != lastId
                            val sizeMod = if (!stack) itemMod else itemMod.layout { m, constraints ->
                                val pl = m.measure(constraints)
                                val height = (peekPx + (pl.height - peekPx) * spread.value).roundToInt().coerceIn(0, pl.height)
                                layout(pl.width, height) { pl.place(0, 0) }
                            }.enterIn(entrance, order, solid = true)
                                .then(arrivals.order[itemKey]?.takeIf { !entering }?.let { Modifier.enterIn(arrivals.entrance, it, solid = true) } ?: Modifier)
                            Column(sizeMod.fillMaxWidth()) {
                                SwipeCard(
                                    card = c, compact = compact, collapsed = covered, dragging = dragging,
                                    open = tray?.takeIf { it.id == c.id }?.tray,
                                    onTray = { side ->
                                        if (side != null && covered) expandedId = c.id
                                        if (side != null && under) bringOut(itemKey)
                                        tray = side?.let { OpenTray(c.id, it) }
                                    },
                                    hint = active && !look.tourDue && order == 0 && !covered && !look.swipeHintSeen && !listState.isScrollInProgress &&
                                        tray == null && !options && !searching && newCardId == null,
                                    onHint = look::dismissSwipeHint,
                                    pin = { onTogglePin(c) }, edit = { onEdit(c.id) }, delete = { deleteId = c.id },
                                    share = { tray = null; shareId = c.id }, piled = under,
                                ) {
                                    if (compact) CompactCardRow(c, open) { onTogglePin(c) }
                                    else CardTile(
                                        c, height = tileHeight, stackReveal = reveal, actionsInset = showCardDots() && !under,
                                        modifier = Modifier.savedDestination(entering).pileEdges(pile, itemKey, 24.dp).pressable {
                                            if (tray == null && covered) expandedId = c.id
                                            else if (tray == null && under) bringOut(itemKey)
                                            else open()
                                        },
                                        sheen = if (entering) ({ shine.value }) else null,
                                    )
                                }
                                if (!compact && !covered) {
                                    dueLabel(c)?.let { DueTag(it, Modifier.pileNote(pile, itemKey).padding(top = 6.dp)) }
                                    if (stack) Spacer(Modifier.height(12.dp))
                                }
                            }
                        } else if (compact) Box(itemMod) { CompactCardRow(c, onClick = open, onTogglePin = { onTogglePin(c) }) }
                        // Stack view: the item reports only the top band as its height and lets the rest of
                        // the card hang below, under the next card. Tapping a band opens that card out.
                        else if (stack) Box(
                            itemMod.fillMaxWidth().layout { m, k ->
                                val pl = m.measure(k)
                                val h = (peekPx + (pl.height - peekPx) * spread.value).roundToInt().coerceIn(0, pl.height)
                                layout(pl.width, h) { pl.place(0, 0) }
                            },
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Column(Modifier.width(tileWidth)) {
                                CardTile(
                                    c, height = tileHeight, stackReveal = reveal,
                                    modifier = Modifier.savedDestination(entering).pressable {
                                        if (reorder.draggingId != null) return@pressable
                                        if (opened || c.id == lastId) onOpen(c.id) else expandedId = c.id
                                    },
                                    sheen = if (entering) ({ shine.value }) else null,
                                )
                                if (opened || c.id == lastId) {
                                    dueLabel(c)?.let { DueTag(it, Modifier.padding(top = 8.dp)) }
                                    QuickCopyRow(c, modifier = Modifier.padding(top = 10.dp, bottom = 12.dp), onTogglePin = { onTogglePin(c) })
                                }
                            }
                        }
                        // Height stays what a 86%-wide card had (so 1.5+ cards fit on screen),
                        // but the card is wider: the side gap is half of the old one.
                        else Box(itemMod.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(Modifier.width(tileWidth)) {
                                CardTile(
                                    c, modifier = Modifier.savedDestination(entering).pressable(onClick = open), height = tileHeight,
                                    sheen = if (entering) ({ shine.value }) else null,
                                )
                                dueLabel(c)?.let { DueTag(it, Modifier.padding(top = 8.dp)) }
                                QuickCopyRow(c, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp), onTogglePin = { onTogglePin(c) })
                            }
                        }
                    }
                }

                if (pinned.isNotEmpty()) {
                    item(key = "h-pinned") { SectionHeader("Pinned", pinned.size, Modifier.pileTitle(pile, "h-pinned").animateItem()) }
                    cardItems(pinned, "p-")
                }
                if (grouped) {
                    rest.groupBy(::bankOf).toSortedMap(String.CASE_INSENSITIVE_ORDER).forEach { (b, list) ->
                        val isCollapsed = b in collapsed
                        item(key = "h-$b") {
                            SectionHeader(b, list.size, Modifier.pileTitle(pile, "h-$b").animateItem(), collapsed = isCollapsed) {
                                collapsed = if (isCollapsed) collapsed - b else collapsed + b
                            }
                        }
                        if (!isCollapsed) cardItems(list, "")
                    }
                } else {
                    if (pinned.isNotEmpty() && rest.isNotEmpty()) item(key = "h-others") { SectionHeader("Others", rest.size, Modifier.pileTitle(pile, "h-others").animateItem()) }
                    cardItems(rest, "")
                }
                if (shown.isEmpty() && modern) item(key = "no-match") {
                    NoMatch("No matching cards") { query = ""; bankFilter = null; typeFilter = null; holderFilter = null }
                } else if (shown.isEmpty()) item(key = "no-match") {
                    Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No matching cards", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = {
                            query = ""
                            bankFilter = null
                            typeFilter = null
                            holderFilter = null
                        }) { Text("Clear search and filters") }
                    }
                }
            }
        }
        if (!isModern) ExtendedFloatingActionButton(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            onClick = onAdd,
            icon = { Icon(Icons.Rounded.Add, "Add card") },
            text = { Text("Add card") },
            expanded = rememberFabExpanded(listState),
            shape = RoundedCornerShape(18.dp),
            elevation = FloatingActionButtonDefaults.elevation(3.dp, 1.dp, 3.dp, 3.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

/** Stack view: how much of each covered card shows (bank and card name). */
private val STACK_PEEK = 58.dp

internal val VIEWS = listOf(
    Segment(CardView.CARDS, "Card view", Icons.Rounded.ViewAgenda),
    Segment(CardView.STACK, "Stacked cards", Icons.Rounded.Layers),
    Segment(CardView.COMPACT, "Compact list", Icons.AutoMirrored.Rounded.ViewList),
)

/** The add button shows its label while the list is at the top or moving up, and shrinks to the icon on the way down. */
@Composable
internal fun rememberFabExpanded(state: LazyListState): Boolean {
    var expanded by remember { mutableStateOf(true) }
    LaunchedEffect(state) {
        var last = 0
        snapshotFlow { state.firstVisibleItemIndex * 100_000 + state.firstVisibleItemScrollOffset }.collect { now ->
            if (now < 40) expanded = true else if (now - last > 6) expanded = false else if (last - now > 6) expanded = true
            last = now
        }
    }
    return expanded
}

/** Icon-only toolbar button (sort, filter, collapse all). Tinted when [highlighted], e.g. a filter is on. */
@Composable
internal fun ToolbarIconButton(
    icon: ImageVector, says: String, highlighted: Boolean = false, modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val bg = shade(if (highlighted) cs.primaryContainer else cs.primaryContainer.copy(alpha = 0f))
    Box(
        modifier.pressScale(source).size(width = 40.dp, height = TOOLBAR_H).clip(RoundedCornerShape(12.dp)).background(bg)
            .clickable(source, ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, says, iconModifier.size(20.dp), tint = if (highlighted) cs.onPrimaryContainer else cs.onSurfaceVariant)
    }
}

/** Small title at the top of a toolbar menu, so the icon's meaning is spelled out once it opens. */
@Composable
internal fun MenuHeader(text: String) {
    Text(
        text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
    )
}

/** Height of the list toolbar rows (sort, views, filter, collapse all). */
internal val TOOLBAR_H = 34.dp

/** Collapse all / expand all for grouped sections (banks, gift card brands), as a toolbar icon. */
@Composable
internal fun CollapseAllButton(allCollapsed: Boolean, onCollapseAll: () -> Unit, onExpandAll: () -> Unit, modifier: Modifier = Modifier) {
    ToolbarIconButton(
        if (allCollapsed) Icons.Rounded.UnfoldMore else Icons.Rounded.UnfoldLess,
        if (allCollapsed) "Expand all" else "Collapse all",
        modifier = modifier,
        onClick = if (allCollapsed) onExpandAll else onCollapseAll,
    )
}

/** Group header; tappable with a chevron when [onToggle] is given. */
@Composable
internal fun SectionHeader(title: String, count: Int, modifier: Modifier = Modifier, collapsed: Boolean = false, onToggle: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    val turn by animateFloatAsState(if (collapsed) -90f else 0f, Motion.std(200), label = "chevron")
    Row(
        modifier.fillMaxWidth().heightIn(min = if (onToggle != null) 40.dp else 32.dp).clip(RoundedCornerShape(10.dp))
            .then(if (onToggle != null) Modifier.clickable(onClickLabel = if (collapsed) "Expand" else "Collapse", onClick = onToggle) else Modifier)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(8.dp))
            Text("$count", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        }
        if (onToggle != null) {
            Icon(Icons.Rounded.ExpandMore, null, Modifier.size(20.dp).graphicsLayer { rotationZ = turn }, tint = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun DueTag(text: String, modifier: Modifier = Modifier) {
    val soon = text == "Due today" || text == "Due tomorrow" || text.startsWith("Due in")
    val cs = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Event, null, Modifier.size(14.dp), tint = if (soon) cs.error else cs.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (soon) cs.error else cs.onSurfaceVariant, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun PinButton(pinned: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val turn by animateFloatAsState(if (pinned) 0f else 45f, Motion.quick(), label = "pin")
    val bg = shade(if (pinned) cs.primary else LocalVaultExtras.current.fill)
    val tint = shade(if (pinned) cs.onPrimary else cs.onSurface)
    Box(
        Modifier.size(38.dp).pressScale(source, 0.94f).clip(RoundedCornerShape(11.dp)).background(bg)
            .clickable(source, ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin, if (pinned) "Unpin" else "Pin to top",
            Modifier.size(18.dp).graphicsLayer { rotationZ = turn }, tint = tint,
        )
    }
}

/**
 * One row of buttons that always fills the width exactly: each child gets its natural (label) width plus an equal share
 * of what is left, or shrinks by the same factor when they don't fit. With [lastAtEnd] the last child keeps its own size.
 */
@Composable
internal fun FitRow(modifier: Modifier = Modifier, spacing: Dp, lastAtEnd: Boolean = false, content: @Composable () -> Unit) {
    Layout({ CapTextScale(1.3f, content) }, modifier.fillMaxWidth()) { measurables, constraints ->
        val n = measurables.size
        if (n == 0) return@Layout layout(constraints.maxWidth, 0) {}
        val gap = spacing.roundToPx()
        val natural = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        val fixed = if (lastAtEnd) natural.last() else 0
        val flexible = if (lastAtEnd) natural.dropLast(1) else natural
        val room = (constraints.maxWidth - gap * (n - 1) - fixed).coerceAtLeast(0)
        val sum = flexible.sum().coerceAtLeast(1)
        val extra = (room - sum) / flexible.size.coerceAtLeast(1)
        val widths = flexible.map { if (sum <= room) it + extra else (it.toFloat() * room / sum).toInt() } + if (lastAtEnd) listOf(fixed) else emptyList()
        val placeables = measurables.mapIndexed { i, m -> m.measure(Constraints.fixedWidth(widths[i].coerceAtLeast(0))) }
        val h = placeables.maxOf { it.height }
        layout(constraints.maxWidth, h) {
            var x = 0
            placeables.forEach { p ->
                p.placeRelative(x, (h - p.height) / 2)
                x += p.width + gap
            }
        }
    }
}

@Composable
internal fun rememberCardPay(card: CreditCard): () -> Unit {
    val ctx = LocalContext.current
    val modern = isModern
    var ask by remember(card.id) { mutableStateOf(false) }
    val art = networkGradient(card.network, design = CardDesigns.forCard(card.bank, card.name))
    fun startPay() {
        // The number goes on the clipboard at once (it's the first field of every payment page);
        // the notification then covers expiry and CVV without reopening the app.
        SecureClipboard.copy(ctx, card.number, "Card number", quiet = true)
        val on = PaySession.start(ctx, card, numberCopied = modern)
        if (modern) {
            val rest = listOfNotNull("expiry".takeIf { card.expiryText != null }, "CVV".takeIf { card.cvv.isNotEmpty() })
            val detail = when {
                rest.isEmpty() -> "It's also in your notifications.".takeIf { on }
                on -> "${rest.joinToString(" and ").replaceFirstChar(Char::uppercase)} ${if (rest.size == 1) "is" else "are"} in your notifications."
                else -> "Turn on notifications to copy ${rest.joinToString(" and ")} without coming back."
            }
            Notices.show(Notice("Card number copied", detail, art = art, action = if (on) null else "Turn on") { openNotificationSettings(ctx) })
        } else if (on) {
            Toast.makeText(ctx, "Number copied. Pull down the notification shade for expiry and CVV.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(ctx, "Turn on TorchKeep notifications in Android settings to use Pay", Toast.LENGTH_LONG).show()
        }
    }
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { startPay() }
    if (modern) NotificationAsk(
        ask && LocalVaultActive.current, gift = false, art = art,
        fields = listOfNotNull("Number", "Expiry".takeIf { card.expiryText != null }, "CVV".takeIf { card.cvv.isNotEmpty() }),
        onAllow = { ask = false; notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS) },
        onCopyOnly = { ask = false; startPay() }, onDismiss = { ask = false },
    )
    return { if (PaySession.hasPermission(ctx)) startPay() else if (modern) { if (notifyAsked(ctx)) startPay() else ask = true } else notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }
}

@Composable
private fun QuickCopyRow(card: CreditCard, modifier: Modifier = Modifier, onTogglePin: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val exp = card.expiryText
    val pay = rememberCardPay(card)
    FitRow(modifier, spacing = 4.dp, lastAtEnd = onTogglePin != null) {
        CopyButton("Number") { SecureClipboard.copy(ctx, card.number, "Card number") }
        CopyButton("Expiry", enabled = exp != null) { exp?.let { SecureClipboard.copy(ctx, it, "Expiry") } }
        CopyButton("CVV", enabled = card.cvv.isNotEmpty()) { SecureClipboard.copy(ctx, card.cvv, "CVV") }
        // Pay: copy buttons in a private notification, so the app needn't be reopened per field.
        CopyButton("Pay", icon = Icons.Rounded.ShoppingCartCheckout) {
            pay()
        }
        onTogglePin?.let { PinButton(card.pinned, it) }
    }
}

/** Copies a field. The icon turns into a tick for a moment, so it's clear which field is on the clipboard. */
@Composable
internal fun CopyButton(label: String, modifier: Modifier = Modifier, enabled: Boolean = true, icon: ImageVector = Icons.Rounded.ContentCopy, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val tint = if (enabled) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.5f)
    var taps by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(taps) { if (taps > 0) { done = true; delay(1400); done = false } }
    Row(
        modifier.pressScale(source, 0.96f).height(38.dp).clip(RoundedCornerShape(11.dp)).background(LocalVaultExtras.current.fill)
            .clickable(source, ripple(), enabled = enabled) { taps++; onClick() }
            .padding(horizontal = if (isTight()) 6.dp else 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The label turns the accent colour too, so a copy shows even when the icon had to go
        FitIconLabel(
            icon = { Swap(done) { d -> Icon(if (d) Icons.Rounded.Check else icon, null, Modifier.size(15.dp), tint = if (d) cs.primary else tint) } },
            label = { Text(label, color = shade(if (done) cs.primary else tint), maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium) },
        )
    }
}

/**
 * Icon + label that always stays inside the width it's given: both when they fit, else the label alone,
 * shrunk down to [minScale] if it still doesn't fit. Never cut off mid-word.
 */
@Composable
internal fun FitIconLabel(icon: @Composable () -> Unit, label: @Composable () -> Unit, gap: Dp = 5.dp, minScale: Float = 0.72f) {
    Layout({ icon(); label() }) { ms, c ->
        val iconP = ms[0].measure(Constraints())
        val textP = ms[1].measure(Constraints())
        val g = gap.roundToPx()
        val full = iconP.width + g + textP.width
        val maxW = if (c.hasBoundedWidth) c.maxWidth else full
        // Keep the icon while the label needs at most a slight shrink beside it
        val withIcon = full <= maxW || (maxW - iconP.width - g) >= textP.width * 0.9f
        val textRoom = if (withIcon) maxW - iconP.width - g else maxW
        val scale = if (textP.width <= textRoom) 1f else (textRoom.toFloat() / textP.width).coerceAtLeast(minScale)
        val textW = minOf((textP.width * scale).roundToInt(), textRoom.coerceAtLeast(0))
        val w = (if (withIcon) iconP.width + g else 0) + textW
        val h = maxOf(if (withIcon) iconP.height else 0, textP.height).coerceAtLeast(c.minHeight)
        layout(w.coerceAtMost(maxW), h) {
            var x = 0
            if (withIcon) { iconP.placeRelative(0, (h - iconP.height) / 2); x = iconP.width + g }
            // Scaled about its centre, so shift it to sit centred in the room it was given
            textP.placeRelativeWithLayer(x + (textW - textP.width) / 2, (h - textP.height) / 2) {
                scaleX = scale; scaleY = scale
            }
        }
    }
}

/** Two states of one small thing trading places: fade with a slight scale, interruptible. */
@Composable
internal fun <T> Swap(state: T, modifier: Modifier = Modifier, align: Alignment = Alignment.Center, content: @Composable (T) -> Unit) {
    AnimatedContent(
        state, modifier,
        transitionSpec = { (fadeIn(Motion.std(180)) + scaleIn(Motion.std(180), 0.8f)) togetherWith (fadeOut(Motion.std(110)) + scaleOut(Motion.std(110), 0.8f)) using null },
        contentAlignment = align, label = "swap",
    ) { content(it) }
}

/** One-line row for the compact view: mini card swatch, name, masked number, expiry. */
@Composable
private fun CompactCardRow(card: CreditCard, onClick: () -> Unit, onTogglePin: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(start = 12.dp, end = if (isModern) 52.dp else 12.dp, top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                (if (isModern) Modifier.flightThumb(card.id) else Modifier).width(56.dp).height(36.dp).clip(RoundedCornerShape(6.dp)).background(
                    CardDesigns.forCard(card.bank, card.name)?.let { Brush.linearGradient(listOf(Color(it.c1), Color(it.c2))) }
                        ?: networkGradient(card.network),
                ),
                contentAlignment = Alignment.BottomEnd,
            ) {
                val light = CardDesigns.forCard(card.bank, card.name)?.let { CardDesign.luminance(it.c2) > 0.25 } ?: false
                NetworkMark(card.network, light, animate = false, compact = true)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (isModern) card.title else "${card.type.label} · ${card.title}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "•••• ${card.last4}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    dueLabel(card)?.let { DueTag(it) }
                }
            }
            card.expiryText?.let {
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        if (card.isExpired) "Expired" else "Expires",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (card.isExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (!isModern) QuickCopyRow(card, modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 12.dp), onTogglePin = onTogglePin)
    }
}

/** Shows [value] masked until tapped; hides itself again after 20 s. */
@Composable
private fun SecretRow(label: String, value: String, masked: String, copyWhat: String) {
    val ctx = LocalContext.current
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(shown) { if (shown) { delay(REVEAL_MS); shown = false } }
    FieldRow(label, if (shown) value else masked, digits = true) {
        RevealIcon(shown, label) { shown = !shown }
        CopyIcon("Copy ${copyWhat.lowercase().replace("cvv", "CVV")}") { SecureClipboard.copy(ctx, value, copyWhat) }
    }
}

@Composable
internal fun RevealIcon(shown: Boolean, what: String, onClick: () -> Unit) {
    IconButton(onClick) {
        Swap(shown) { s -> Icon(if (s) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (s) "Hide $what" else "Show $what", Modifier.size(21.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
internal fun CopyIcon(label: String, onClick: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(taps) { if (taps > 0) { done = true; delay(1400); done = false } }
    IconButton({ taps++; onClick() }) {
        Swap(done) { d -> Icon(if (d) Icons.Rounded.Check else Icons.Rounded.ContentCopy, label, Modifier.size(20.dp), tint = if (d) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** Label over value. Changing the value (show/hide) crossfades it in place. */
@Composable
fun FieldRow(label: String, value: String, digits: Boolean = false, actions: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Crossfade(value, animationSpec = Motion.std(180), label = "value") { v ->
                Text(v, style = MaterialTheme.typography.bodyLarge, letterSpacing = if (digits) 0.6.sp else androidx.compose.ui.unit.TextUnit.Unspecified)
            }
        }
        actions()
    }
}

@Composable
internal fun RowDivider() = HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)

@Composable
fun CreditDetailScreen(
    card: CreditCard,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSaveNotes: (String) -> Unit,
    onTogglePin: () -> Unit = {},
    onExternalLaunch: () -> Unit = {},
) {
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmShare by remember { mutableStateOf(false) }
    var revealTile by remember { mutableStateOf(false) }
    LaunchedEffect(revealTile) { if (revealTile) { delay(REVEAL_MS); revealTile = false } }

    VaultScaffold(
        topBar = {
            VaultTopBar(
                title = { Text(card.name.ifBlank { card.title }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = onTogglePin) {
                        Icon(if (card.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin, if (card.pinned) "Unpin" else "Pin to top")
                    }
                    IconButton(onClick = { confirmShare = true }) { Icon(Icons.Rounded.Share, "Share card details") }
                    IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Edit") }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Rounded.Delete, "Delete") }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        ) {
            // The same height as on the wallet: the card only has to move between the two, never stretch.
            CardTile(card, revealNumber = revealTile, height = if (isModern) walletTileHeight() else null, modifier = Modifier.flightTarget(card.id).pressable(label = if (revealTile) "Hide number" else "Show number") { revealTile = !revealTile })
            Column(Modifier.pageReveal()) {
            Spacer(Modifier.height(16.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    SecretRow("Card number", Fmt.cardNumber(card.number), "•••• •••• •••• ${card.last4}", "Card number")
                    RowDivider()
                    card.expiryText?.let { exp ->
                        FieldRow("Expiry", exp + if (card.isExpired) "  (expired)" else "", digits = true) {
                            CopyIcon("Copy expiry") { SecureClipboard.copy(ctx, exp, "Expiry") }
                        }
                        RowDivider()
                    }
                    if (card.cvv.isNotEmpty()) {
                        SecretRow("CVV", card.cvv, "•".repeat(card.cvv.length), "CVV")
                        RowDivider()
                    }
                    if (card.holder.isNotBlank()) {
                        FieldRow("Name on card", card.holder) {
                            CopyIcon("Copy name") { SecureClipboard.copy(ctx, card.holder, "Name") }
                        }
                        RowDivider()
                    }
                    FieldRow("Card type", card.type.label)
                    RowDivider()
                    FieldRow("Network", card.network.label)
                    card.nextDue()?.let { due ->
                        RowDivider()
                        FieldRow(
                            "Payment due",
                            dueRuleText(card) + " · next ${due.format(java.time.format.DateTimeFormatter.ofPattern("EEE, d MMM"))}\n" + reminderText(card),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            NotesSection(card.notes, onSaveNotes)
            }
        }
    }

    // Number, expiry and CVV on 3 lines, sent to the app the user picks. It leaves TorchKeep for good, so ask first.
    if (confirmShare) CardShareDialog(card, onExternalLaunch, copyByDefault = false) { confirmShare = false }

    VaultDialog(
        confirmDelete, { confirmDelete = false }, "Delete this card?",
        buttons = {
            TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            PrimaryButton(onClick = { confirmDelete = false; onDelete() }, danger = true) { Text("Delete") }
        },
    ) { Text("${card.title} ending ${card.last4} will be removed from this phone.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
}


@Composable
private fun CardShareDialog(
    card: CreditCard,
    onExternalLaunch: () -> Unit,
    copyByDefault: Boolean,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val reauth = com.captaintorch.vault.security.rememberReauth(onExternalLaunch)
    var includeCvv by remember(card.id) { mutableStateOf(false) }
    var copy by remember(card.id) { mutableStateOf(copyByDefault) }

    fun share(withCvv: Boolean, copyText: Boolean) {
        onDismiss()
        // Both destinations require the same fresh hardware-backed check as detail-screen sharing.
        reauth.confirm("Share card details") {
            val text = Fmt.cardDetails(card, withCvv)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            if (copyText) SecureClipboard.copy(ctx, text, "Card details")
            try {
                ctx.startActivity(Intent.createChooser(send, "Share card details"))
            } catch (_: android.content.ActivityNotFoundException) {
                if (Notices.onScreen) Notices.show(Notice("No app to share with", icon = Icons.Rounded.SearchOff))
                else Toast.makeText(ctx, "No app available to share text", Toast.LENGTH_SHORT).show()
            }
        }
    }

    VaultDialog(
        true, onDismiss, "Share card ending ${card.last4}?",
        buttons = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
            PrimaryButton(onClick = { share(includeCvv, copy) }) { Text(if (copy) "Copy and share" else "Share") }
        },
    ) {
        Text(
            "Shares the full number, card name, expiry and cardholder when available. Android may preview them. TorchKeep can’t erase them from another app.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (card.cvv.isNotBlank()) CardCheckbox("Include CVV", includeCvv) { includeCvv = it }
        CardCheckbox("Also copy to clipboard", copy) { copy = it }
        if (copy) Text(
            "Copied before you pick an app. Clearing after 45 seconds won’t erase keyboard history.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CardCheckbox(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VaultCheckbox(checked, null)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

private val PICKABLE = listOf(
    Network.VISA, Network.MASTERCARD, Network.RUPAY, Network.AMEX,
    Network.DINERS, Network.DISCOVER, Network.JCB, Network.UNKNOWN,
)

internal fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun CreditEditScreen(
    existing: CreditCard?,
    method: CardInput = CardInput.MANUAL,
    recentBanks: List<String> = emptyList(),
    /** Salted hashes (NumberKeys) of the other saved cards' numbers. */
    takenNumbers: Set<String>,
    savedHolders: List<String>,
    onBack: () -> Unit,
    onSave: (CreditCard, Boolean) -> Unit,
    onExternalLaunch: () -> Unit = {},
    /** Read from a photo shared into TorchKeep: fills the new card's form once. */
    initialScan: com.captaintorch.vault.parse.ScannedCard? = null,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var bank by remember { mutableStateOf(existing?.bank.orEmpty()) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var number by remember { mutableStateOf(existing?.number.orEmpty()) }
    var type by remember { mutableStateOf(existing?.type ?: CardType.CREDIT) }
    var holder by remember { mutableStateOf(existing?.holder ?: savedHolders.firstOrNull().orEmpty()) }
    val knownHolder = savedHolders.any { it.equals(holder.trim(), ignoreCase = true) }
    var saveHolder by remember(holder.trim().lowercase()) { mutableStateOf(knownHolder) }
    var expiry by remember {
        mutableStateOf(
            if (existing?.expMonth != null && existing.expYear != null) "%02d%02d".format(existing.expMonth, existing.expYear % 100) else "",
        )
    }
    var cvv by remember { mutableStateOf(existing?.cvv.orEmpty()) }
    var showCvv by remember { mutableStateOf(false) }
    // The form survives the lock screen for a few minutes; a CVV typed into it doesn't.
    val active = LocalVaultActive.current
    LaunchedEffect(active) {
        if (!active && cvv != existing?.cvv.orEmpty()) { cvv = ""; showCvv = false }
    }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    /** Network picked by hand; null = follow what the number says. */
    var picked by remember { mutableStateOf(existing?.networkChoice) }
    var dueText by remember { mutableStateOf(existing?.dueDay?.toString().orEmpty()) }
    var fromBill by remember { mutableStateOf(existing?.dueFromBill == true) }
    var billText by remember { mutableStateOf(existing?.billDay?.toString().orEmpty()) }
    var afterText by remember { mutableStateOf(existing?.dueAfterBill?.toString().orEmpty()) }
    var remind by remember { mutableStateOf(existing?.remindDays.orEmpty().toSet()) }
    var remindAt by remember { mutableStateOf(existing?.remindAt ?: CreditCard.DEFAULT_REMIND_AT) }
    var pickTime by remember { mutableStateOf(false) }
    val dueDay = dueText.toIntOrNull()?.takeIf { it in 1..31 }
    val billDay = billText.toIntOrNull()?.takeIf { it in 1..31 }
    val dueAfter = afterText.toIntOrNull()?.takeIf { it in 1..60 }
    /** The due rule as it will be saved, or null if none (or not valid yet). */
    val rule = when {
        type == CardType.DEBIT -> null
        !fromBill -> dueDay?.let { CreditCard(number = "", dueDay = it) }
        billDay != null && dueAfter != null -> CreditCard(number = "", billDay = billDay, dueAfterBill = dueAfter)
        else -> null
    }
    val dueInvalid = if (fromBill) (billText.isNotEmpty() && billDay == null) || (afterText.isNotEmpty() && dueAfter == null) ||
        (billText.isEmpty() != afterText.isEmpty())
    else dueText.isNotEmpty() && dueDay == null

    val toExpiry = remember { FocusRequester() }
    val toCvv = remember { FocusRequester() }
    var nfcOpen by remember { mutableStateOf(false) }
    var scanMenu by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    var fillMsg by remember { mutableStateOf<String?>(null) }
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (!ok) fillMsg = "Notifications are off for TorchKeep, so reminders can't show. Allow them in Settings > Apps > TorchKeep."
    }
    fun chooseReminder(days: Int?) {
        remind = when {
            days == null -> emptySet()
            days in remind -> remind - days
            else -> remind + days
        }
        if (days != null && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                fillMsg = "Notifications are off for TorchKeep. Allow them in Settings > Apps > TorchKeep."
            }
        }
    }

    val detected = Network.detect(number)
    val network = picked ?: detected
    val numberOk = number.length in 12..19
    val luhnOk = luhnValid(number)
    val duplicate = number.isNotEmpty() && com.captaintorch.vault.security.NumberKeys.of(number) in takenNumbers
    val expMonth = expiry.take(2).toIntOrNull()
    val expYear = expiry.drop(2).toIntOrNull()?.let { 2000 + it }
    val expiryOk = expiry.isEmpty() || (expiry.length == 4 && expMonth in 1..12)
    val cvvMax = if (network == Network.AMEX) 4 else 3
    val canSave = numberOk && expiryOk && !duplicate

    // Bank from the first 6 digits. It only fills an empty Bank field, or one it filled itself,
    // so a bank the user typed or picked is never replaced.
    val binHit = remember(number.take(6)) { BinTable.lookup(ctx, number) }
    var autoBank by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(binHit) {
        val auto = autoBank
        if (bank.isBlank() || (auto != null && bank == auto)) {
            val next = binHit?.bank
            if (next != null) {
                if (next != bank && name.isNotBlank() && CardCatalog.issuerFor(next)?.cards?.none { it.equals(name, true) } == true &&
                    CardCatalog.issuers.any { i -> i.cards.any { it.equals(name, true) } }
                ) name = ""
                bank = next
                autoBank = next
            } else if (auto != null) {
                bank = ""
                autoBank = null
            }
        }
    }

    fun fill(num: String?, month: Int?, year: Int?, name: String?, source: String, cv: String? = null) {
        val got = mutableListOf<String>()
        num?.let { number = it.take(19); picked = null; got += "number" }
        if (month != null && year != null) { expiry = "%02d%02d".format(month, year % 100); got += "expiry" }
        cv?.let { cvv = it; got += "CVV" }
        name?.let { holder = it.uppercase(); got += "name" }
        fillMsg = if (got.isEmpty()) "$source: couldn't read anything. Try again or type it in."
        else "$source filled the ${got.joinToString(", ")}. Check it before saving" +
            (if (num != null && cv == null) ", and add the CVV from the back of the card." else ".")
    }

    LaunchedEffect(Unit) { initialScan?.let { fill(it.number, it.expMonth, it.expYear, it.holder, "Shared photo") } }

    /** Fills the form from copied text, e.g. number, expiry and CVV on 3 lines. */
    fun pasteFromClipboard() {
        val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
        val text = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()
        if (text.isBlank()) {
            fillMsg = "Nothing to paste. Copy the card details (number, expiry, CVV) first, then tap paste."
            return
        }
        val p = CardTextParser.parse(text.lines())
        fill(p.number, p.expMonth, p.expYear, p.holder, "Paste", CardTextParser.cvv(text, p.number))
    }

    fun runScan(uri: Uri, temp: File?) {
        scanning = true
        fillMsg = null
        scope.launch {
            val result = runCatching { CardScanner.scan(ctx, uri) }
            temp?.delete()
            scanning = false
            result.onSuccess { c -> fill(c.number, c.expMonth, c.expYear, c.holder, "Photo scan") }
                .onFailure { e -> ErrorLog.record(ctx, "Card photo scan", e); fillMsg = "Photo scan failed. Try a sharper photo in good light, or type the details." }
        }
    }

    var cameraFile by remember { mutableStateOf<File?>(null) }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = cameraFile
        cameraFile = null
        if (f == null) return@rememberLauncherForActivityResult
        if (!ok || f.length() == 0L) { f.delete(); return@rememberLauncherForActivityResult }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.scans", f)
        runScan(uri, f)
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) runScan(uri, null)
    }

    fun launchCamera() {
        val dir = File(ctx.cacheDir, "scans").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() } // leftovers from an interrupted scan
        val f = File(dir, "card-${System.nanoTime()}.jpg")
        cameraFile = f
        runCatching { takePhoto.launch(FileProvider.getUriForFile(ctx, "${ctx.packageName}.scans", f)) }
            .onSuccess { onExternalLaunch() }
            .onFailure { cameraFile = null; fillMsg = "No camera app found." }
    }

    fun launchGallery() {
        onExternalLaunch()
        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    /** 2.0 adds and edits on the same screen; Classic keeps its long form for both. */
    val guided = isModern
    var testMsg by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    var reverse by remember { mutableStateOf(false) }
    var methods by remember { mutableStateOf(false) }
    var catalogue by remember { mutableStateOf<Boolean?>(null) }
    var reminders by remember { mutableStateOf(false) }
    var noteOpen by remember { mutableStateOf(false) }
    val noteTarget = remember { BringIntoViewRequester() }
    val dueTarget = remember { BringIntoViewRequester() }
    LaunchedEffect(noteOpen) {
        if (noteOpen) { withFrameNanos { }; noteTarget.bringIntoView() }
    }
    LaunchedEffect(reminders, type) {
        if (reminders && type == CardType.CREDIT) { withFrameNanos { }; dueTarget.bringIntoView() }
    }
    fun capture(input: CardInput) {
        methods = false
        focus.clearFocus()
        when (input) {
            CardInput.TAP -> { fillMsg = null; nfcOpen = true }
            CardInput.CAMERA -> launchCamera()
            CardInput.GALLERY -> launchGallery()
            CardInput.PASTE -> pasteFromClipboard()
            CardInput.MANUAL -> Unit
        }
    }
    LaunchedEffect(Unit) { if (guided && existing == null && active) capture(method) }
    LaunchedEffect(active) {
        if (!active) { methods = false; catalogue = null; reverse = false }
    }
    if (active && methods) CaptureSheet({ methods = false }, editing = existing != null, ::capture)
    if (active) catalogue?.let { banks ->
        CatalogueSheet(banks, bank, if (banks) bank else name, recentBanks, { catalogue = null }) { choice ->
            if (banks) {
                if (bank != choice.label && name.isNotBlank() &&
                    CardCatalog.issuerFor(choice.label)?.cards?.none { it.equals(name, true) } == true &&
                    CardCatalog.issuers.any { i -> i.cards.any { it.equals(name, true) } }
                ) name = ""
                bank = choice.label
                autoBank = null
            } else {
                name = choice.label
                choice.detail?.let { bank = it; autoBank = null }
            }
        }
    }

    VaultScaffold(
        topBar = {
            VaultTopBar(
                title = { Text(if (existing == null) "Add bank card" else "Edit card") },
                actions = {
                    if (guided) TextButton({ focus.clearFocus(); methods = true }, enabled = !scanning) {
                        Icon(Icons.Rounded.DocumentScanner, null, Modifier.size(18.dp))
                        Text("  Autofill")
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
            )
        },
        bottomBar = {
            SaveBar(
                onClick = {
                    if (guided) focus.clearFocus()
                    onSave(
                        (existing ?: CreditCard(number = number)).copy(
                            bank = bank.trim(), name = name.trim(), holder = holder.trim(), number = number,
                            expMonth = if (expiry.length == 4) expMonth else null,
                            expYear = if (expiry.length == 4) expYear else null,
                            cvv = cvv.take(cvvMax), notes = notes.trim(),
                            networkChoice = picked?.takeIf { it != detected },
                            type = type,
                            dueDay = rule?.dueDay,
                            billDay = rule?.billDay,
                            dueAfterBill = rule?.dueAfterBill,
                            remindDays = if (rule != null) remind.sorted() else emptyList(),
                            remindAt = if (type == CardType.CREDIT) remindAt else CreditCard.DEFAULT_REMIND_AT,
                        ),
                        saveHolder,
                    )
                },
                enabled = canSave && (type == CardType.DEBIT || !dueInvalid),
                glass = guided,
                label = "Save card",
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val preview = CreditCard(
                bank = bank, name = name, holder = holder, number = if (isModern) number else number.ifEmpty { "0000" },
                expMonth = expMonth?.takeIf { expiryOk && expiry.length == 4 }, expYear = expYear?.takeIf { expiryOk && expiry.length == 4 },
                networkChoice = network, type = type,
            )
            if (guided) EntryPreview(preview, reverse, cvv.length)
            else CardTile(preview, revealNumber = true, animateMarks = true)

            if (isModern) {
                Segmented(CardType.entries.map { Segment(it, "${it.label} card") }, type, { type = it },
                    Modifier.fillMaxWidth(), height = 46.dp)
            } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardType.entries.forEach { option ->
                    ChoicePill(type == option, "${option.label} card") { type = option }
                }
            }

            if (guided) {
                if (scanning) Text("Reading card…", Modifier.breathe())
            } else {
                // Fill from the card itself
                // One row: Tap card | Scan photo | paste. Tight padding and single-line labels so nothing wraps.
                CapTextScale(1.3f) {
                val longest = textWidth("Scan photo", MaterialTheme.typography.labelLarge)
                BoxWithConstraints {
                // Half of what the paste button (46) and the gaps (16) leave, less the padding (20) and icon (24)
                val icons = (maxWidth - 62.dp) / 2 - 44.dp >= longest
                val fillPad = PaddingValues(horizontal = if (icons) 10.dp else 3.dp, vertical = 8.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SoftButton(onClick = { fillMsg = null; nfcOpen = true }, modifier = Modifier.weight(if (icons) 1f else 0.8f), contentPadding = fillPad) {
                        if (icons) {
                            Icon(Icons.Rounded.Nfc, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("Tap card", maxLines = 1, softWrap = false)
                    }
                    Box(Modifier.weight(1f)) { // the longer label gets more of a tight row
                        SoftButton(onClick = { scanMenu = true }, enabled = !scanning, modifier = Modifier.fillMaxWidth(), contentPadding = fillPad) {
                            if (icons) {
                                Icon(Icons.Rounded.DocumentScanner, null, Modifier.size(18.dp).then(if (scanning) Modifier.breathe() else Modifier))
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (scanning) "Reading…" else "Scan photo", maxLines = 1, softWrap = false)
                        }
                        VaultMenu(scanMenu, { scanMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Take a photo") },
                                leadingIcon = { Icon(Icons.Rounded.PhotoCamera, null) },
                                onClick = { scanMenu = false; launchCamera() },
                            )
                            DropdownMenuItem(
                                text = { Text("Choose from gallery") },
                                leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, null) },
                                onClick = { scanMenu = false; launchGallery() },
                            )
                        }
                    }
                    // Same outlined style as the two buttons beside it.
                    SoftButton(onClick = ::pasteFromClipboard, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        Icon(Icons.Rounded.ContentPaste, "Paste card details", Modifier.size(18.dp))
                    }
                }
                }
                }
            }
            fillMsg?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            VaultField(
                number, { v ->
                    val next = v.filter(Char::isDigit).take(19)
                    val typed = next.length == number.length + 1
                    number = next
                    // A complete, valid number moves on to the expiry by itself.
                    val full = if (Network.detect(next) == Network.AMEX) 15 else 16
                    if (typed && next.length == full && luhnValid(next) && expiry.isEmpty()) toExpiry.requestFocus()
                },
                label = { Text("Card number") }, singleLine = true, modifier = Modifier.fillMaxWidth().animateContentSize(Motion.std(180)),
                trailingIcon = if (guided) ({ NetworkPicker(network, detected, PICKABLE) { picked = it } }) else null,
                visualTransformation = CardNumberTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = duplicate || (number.length >= 12 && !luhnOk),
                supportingText = when {
                    duplicate -> "This card is already saved"
                    number.length >= 12 && !luhnOk -> "Number doesn't pass the checksum, double-check it"
                    else -> null
                }?.let { msg -> { Text(msg) } },
            )

            if (!guided) {
                Text("Network", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PICKABLE.forEach { n ->
                        ChoicePill(network == n, n.label) { picked = if (n == detected) null else n }
                    }
                }
            }
            if (picked != null && detected != Network.UNKNOWN && picked != detected) {
                Text(
                    if (guided) "Looks like ${detected.label}. Choose Auto in the network menu to reset." else "The number looks like ${detected.label}. Tap it to switch back.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VaultField(
                    expiry, { v ->
                        val next = v.filter(Char::isDigit).take(4)
                        val typed = next.length == expiry.length + 1
                        expiry = next
                        if (typed && next.length == 4 && next.take(2).toInt() in 1..12 && cvv.isEmpty()) toCvv.requestFocus()
                    },
                    label = { Text("Expiry MM/YY") }, singleLine = true, modifier = Modifier.weight(1f).focusRequester(toExpiry),
                    visualTransformation = ExpiryTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = !expiryOk,
                )
                VaultField(
                    cvv, { v -> cvv = v.filter(Char::isDigit).take(cvvMax) },
                    label = { Text("CVV") }, singleLine = true, modifier = Modifier.weight(1f).focusRequester(toCvv).onFocusChanged { reverse = it.isFocused },
                    visualTransformation = if (showCvv) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = { showCvv = !showCvv }) {
                            Icon(if (showCvv) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (showCvv) "Hide CVV" else "Show CVV")
                        }
                    },
                )
            }
            SuggestField(
                value = holder, onValueChange = { holder = it }, label = "Name on card",
                suggestions = savedHolders
                    .filter { knownHolder || it.contains(holder.trim(), ignoreCase = true) }
                    .map { Suggestion(it) },
                onPick = { holder = it.label },
            )
            if (holder.isNotBlank()) {
                CardCheckbox("Remember this name on this device", saveHolder) { saveHolder = it }
            }
            if (guided) {
                Panel(Modifier.fillMaxWidth()) {
                    EntryOption("Bank", bank.ifBlank { "Choose bank" }, Icons.Rounded.AccountBalance) {
                        focus.clearFocus(); catalogue = true
                    }
                    RowDivider()
                    EntryOption("Card", name.ifBlank { "Choose card" }, Icons.Rounded.CreditCard) {
                        focus.clearFocus(); catalogue = false
                    }
                }
                if (autoBank != null && bank == autoBank) {
                    Text("Suggested from your card number" + (binHit?.hint?.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (type == CardType.CREDIT) {
                    EntryOption("Payment reminders", if (dueInvalid) "Check date" else rule?.nextDue()?.let { Fmt.date(it) }.orEmpty(),
                        Icons.Rounded.Event, reminders) { focus.clearFocus(); reminders = !reminders }
                }
            } else {
                val bankHits = remember(bank) { BankBrands.banks(bank).map { Suggestion(it) } }
                SuggestField(
                    value = bank, onValueChange = { bank = it },
                    label = "Bank", placeholder = "Pick or type, e.g. HDFC Bank",
                    suggestions = bankHits,
                    supportingText = if (autoBank != null && bank == autoBank) {
                        "Found from the card number" + (binHit?.hint?.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: "") + ". Change it if it's wrong."
                    } else null,
                    onPick = { s ->
                        if (s.label != bank) {
                            bank = s.label
                            // A card name from another bank's list no longer fits
                            if (name.isNotBlank() && CardCatalog.issuerFor(s.label)?.cards?.none { it.equals(name, true) } == true &&
                                CardCatalog.issuers.any { i -> i.cards.any { it.equals(name, true) } }
                            ) name = ""
                        }
                    },
                )
                val known = CardCatalog.issuerFor(bank) != null
                val cardHits = remember(bank, name) {
                    CardCatalog.cards(bank, name).map { Suggestion(it.card, if (known) null else it.bank) }
                }
                SuggestField(
                    value = name, onValueChange = { name = it },
                    label = "Card name", placeholder = if (known) "Pick from the list or type" else "Regalia Gold",
                    suggestions = cardHits,
                    supportingText = if (!known && bank.isBlank()) "Type a card name to find it in any bank" else null,
                    onPick = { s ->
                        name = s.label
                        s.detail?.let { bank = it }
                    },
                )
            }
            if (type == CardType.CREDIT && (!guided || reminders)) {
                Text("Payment due", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (guided) Segmented(listOf(Segment(false, "Same day monthly"), Segment(true, "Days after bill")), fromBill, { fromBill = it },
                    Modifier.fillMaxWidth(), height = 46.dp)
                else Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(!fromBill, "Same day every month") { fromBill = false }
                    ChoicePill(fromBill, "Days after bill date") { fromBill = true }
                }
                val nextDueText = rule?.nextDue()?.format(java.time.format.DateTimeFormatter.ofPattern("'Next due:' EEE, d MMM"))
                if (!fromBill) {
                    VaultField(
                        dueText, { v -> dueText = v.filter(Char::isDigit).take(2) },
                        label = { Text("Due day of the month (optional)") }, placeholder = { Text("e.g. 15") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = dueText.isNotEmpty() && dueDay == null,
                        supportingText = {
                            Text(
                                when {
                                    dueText.isEmpty() -> "Set it to get a reminder before the bill is due"
                                    dueDay == null -> "Enter a day from 1 to 31"
                                    else -> nextDueText.orEmpty()
                                },
                            )
                        },
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VaultField(
                            billText, { v -> billText = v.filter(Char::isDigit).take(2) },
                            label = { Text("Bill day") }, placeholder = { Text("e.g. 3") },
                            singleLine = true, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = billText.isNotEmpty() && billDay == null,
                        )
                        VaultField(
                            afterText, { v -> afterText = v.filter(Char::isDigit).take(2) },
                            label = { Text("Due after (days)") }, placeholder = { Text("e.g. 18") },
                            singleLine = true, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = afterText.isNotEmpty() && dueAfter == null,
                        )
                    }
                    Text(
                        when {
                            billText.isNotEmpty() && billDay == null -> "Bill day is a day of the month, 1 to 31"
                            afterText.isNotEmpty() && dueAfter == null -> "Days after the bill, 1 to 60"
                            nextDueText != null -> "$nextDueText · the date moves with the length of each month, like your bank's"
                            else -> "For cards whose due date is a set number of days after the bill (statement) date"
                        },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (guided) Spacer(Modifier.fillMaxWidth().height(4.dp).bringIntoViewRequester(dueTarget))
                if (rule != null && guided) Column {
                    BlockTitle("Remind me")
                    DayGrid(remind, DUE_CHOICES) { chooseReminder(it) }
                    if (remind.isNotEmpty()) {
                        TimeRow(java.time.LocalTime.of(remindAt / 60, remindAt % 60).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))) {
                            focus.clearFocus(); pickTime = true
                        }
                        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SoftButton({
                                runCatching { ctx.startActivity(com.captaintorch.vault.reminder.Reminders.soundSettings(ctx)) }
                                    .onSuccess { onExternalLaunch() }
                            }, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Sound") }
                            SoftButton({
                                testMsg = if (com.captaintorch.vault.reminder.Reminders.test(ctx)) "Test reminder sent. Check your notifications."
                                else "Notifications are off for TorchKeep. Allow them in Settings > Apps > TorchKeep > Notifications."
                            }, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Send a test") }
                        }
                        testMsg?.let {
                            Text(it, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ReminderHealth(onExternalLaunch)
                        PrivacyNote("Reminders use only the card's name and due date, kept encrypted. Never the number.")
                    }
                } else if (rule != null) {
                    Text("Remind me", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChoicePill(remind.isEmpty(), "No reminder") { chooseReminder(null) }
                        DUE_CHOICES.forEach { (d, label) -> ChoicePill(d in remind, label) { chooseReminder(d) } }
                    }
                    if (remind.isNotEmpty()) {
                        val timeText = java.time.LocalTime.of(remindAt / 60, remindAt % 60).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Pick as many as you like. Reminders at $timeText.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { pickTime = true }) { Text("Change time") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = {
                                runCatching { ctx.startActivity(com.captaintorch.vault.reminder.Reminders.soundSettings(ctx)) }
                                    .onSuccess { onExternalLaunch() }
                            }) { Text("Reminder sound") }
                            TextButton(onClick = {
                                fillMsg = if (com.captaintorch.vault.reminder.Reminders.test(ctx)) "Test reminder sent. Check your notifications."
                                else "Notifications are off for TorchKeep. Allow them in Settings > Apps > TorchKeep > Notifications."
                            }) { Text("Send a test") }
                        }
                        ReminderHealth(onExternalLaunch)
                        Text(
                            "For reminders, only the card's name and due date rule are kept outside the vault, encrypted with a separate hardware key. Never the number.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (guided) EntryOption("Notes", notes.trim().lineSequence().first(), Icons.AutoMirrored.Rounded.Notes, noteOpen) {
                focus.clearFocus(); noteOpen = !noteOpen
            }
            if (!guided || noteOpen) VaultField(
                notes, { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth().bringIntoViewRequester(noteTarget), minLines = 2,
            )
        }
    }

    if (pickTime) {
        val state = androidx.compose.material3.rememberTimePickerState(remindAt / 60, remindAt % 60, is24Hour = false)
        VaultDialog(
            true, { pickTime = false }, "Reminder time",
            buttons = {
                val set = { remindAt = state.hour * 60 + state.minute; pickTime = false }
                if (guided) {
                    SoftButton({ pickTime = false }, Modifier.weight(1f).heightIn(min = 48.dp), contentPadding = SideBySide) { ButtonLabel("Cancel") }
                    PrimaryButton(set, Modifier.weight(1f), contentPadding = SideBySide) { ButtonLabel("Set time") }
                } else {
                    TextButton(onClick = { pickTime = false }) { Text("Cancel") }
                    TextButton(onClick = set) { Text("OK") }
                }
            },
        ) {
            androidx.compose.material3.TimePicker(state, if (guided) Modifier.fillMaxWidth().padding(top = 10.dp) else Modifier)
        }
    }

    TapCardDialog(
        open = nfcOpen,
        onDismiss = { nfcOpen = false },
        onOpenSettings = {
            nfcOpen = false
            runCatching { ctx.startActivity(Intent(Settings.ACTION_NFC_SETTINGS)) }
                .onSuccess { onExternalLaunch() }
        },
        onCard = { c ->
            nfcOpen = false
            fill(c.number, c.expMonth, c.expYear, c.holder, "Card tap")
        },
    )
}

/** Main action of a form, always in reach above the keyboard. */
@Composable
internal fun SaveBar(onClick: () -> Unit, enabled: Boolean, label: String, glass: Boolean = false) {
    Box(Modifier.fillMaxWidth().then(if (isModern) Modifier else Modifier.background(MaterialTheme.colorScheme.background)).imePadding().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        val base = Modifier.fillMaxWidth().height(52.dp)
        val button = if (glass && !enabled) base.background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium) else base
        PrimaryButton(onClick = onClick, enabled = enabled, modifier = button) { Text(label, style = MaterialTheme.typography.labelLarge) }
    }
}

/** Slow fade in and out while something is being waited for. */
@Composable
internal fun Modifier.breathe(): Modifier {
    val t = rememberInfiniteTransition(label = "breathe")
    val a by t.animateFloat(1f, 0.35f, infiniteRepeatable(tween(850), RepeatMode.Reverse), label = "a")
    return graphicsLayer { alpha = a }
}

private fun dueRuleText(card: CreditCard): String =
    if (card.dueFromBill) "${card.dueAfterBill} days after the bill on the ${ordinal(card.billDay!!)}"
    else "${ordinal(card.dueDay!!)} of every month"

private fun reminderText(card: CreditCard): String {
    val days = card.remindDays.sorted()
    if (days.isEmpty()) return "No reminder"
    val parts = days.map { when (it) { 0 -> "on the day"; 1 -> "1 day before"; else -> "$it days before" } }
    val time = java.time.LocalTime.of(card.remindAt / 60, card.remindAt % 60).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))
    return "Reminders " + parts.joinToString(", ") + " at $time"
}

/** Warns when the phone may delay or block reminders, with a button to fix each. */
@Composable
internal fun ReminderHealth(onExternalLaunch: () -> Unit) {
    val ctx = LocalContext.current
    // Re-checked when the user comes back from Settings
    var tick by remember { mutableStateOf(0) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(owner) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val onTime = remember(tick) { com.captaintorch.vault.reminder.Reminders.canBeOnTime(ctx) }
    val battery = remember(tick) { com.captaintorch.vault.reminder.Reminders.batteryRestricted(ctx) }
    fun open(i: Intent) { runCatching { ctx.startActivity(i) }.onSuccess { onExternalLaunch() } }
    fun allowAlarms() = open(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, android.net.Uri.parse("package:${ctx.packageName}")))
    fun appInfo() = open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${ctx.packageName}")))
    if (isModern) {
        if (!onTime || battery) Column {
            BlockTitle("On this phone")
            Column(Modifier.offset(y = (-8).dp)) {
                if (!onTime) PhoneFix(Icons.Rounded.Alarm, "Arrive on time", "Without this, reminders can be a few minutes late.", "Allow", ::allowAlarms)
                if (battery) PhoneFix(Icons.Rounded.BatterySaver, "Battery saving",
                    "Set Battery to Unrestricted so reminders aren't stopped. On Xiaomi, Oppo and Vivo, allow Autostart too.", "Open", ::appInfo)
            }
        }
        return
    }
    if (!onTime) Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Reminders can arrive a few minutes late. Allow \"Alarms & reminders\" to get them on time.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
        )
        TextButton(onClick = ::allowAlarms) { Text("Allow") }
    }
    if (battery) Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Some phones stop reminders to save battery. In App info > Battery, choose Unrestricted (on Xiaomi, Oppo and Vivo also allow Autostart).",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f),
        )
        TextButton(onClick = ::appInfo) { Text("App info") }
    }
}

private val DUE_CHOICES = listOf(0 to "On the day", 1 to "1 day before", 2 to "2 days", 3 to "3 days", 5 to "5 days", 7 to "A week", 10 to "10 days")

private fun ordinal(n: Int): String = n.toString() + when {
    n % 100 in 11..13 -> "th"
    n % 10 == 1 -> "st"
    n % 10 == 2 -> "nd"
    n % 10 == 3 -> "rd"
    else -> "th"
}

/** How many 60ths of a second a frame took. A late frame catches up by two at most, so the list never leaps. */
internal fun frameShare(nanos: Long): Float = (nanos * 60 / 1e9f).coerceIn(0f, 2f)

/**
 * Hold-and-drag reordering for the credit card list. While a card is lifted, [order] holds every
 * card id in the new order; a card only moves within its own section (Pinned or the rest).
 */
private class CardReorder(private val listState: LazyListState, private val scope: CoroutineScope) {
    var draggingId by mutableStateOf<String?>(null)
        private set
    var offset by mutableFloatStateOf(0f)
        private set
    var order by mutableStateOf<List<String>?>(null)

    // Refreshed on every composition of the list.
    var sections: List<List<String>> = emptyList()
    var keyOf: (String) -> String = { it }
    var sortedIds: List<String> = emptyList()
    var lazyKeys: List<String> = emptyList()
    var onMove: () -> Unit = {}

    private var autoScroll: Job? = null
    /** Layout seen when the last move happened: wait for a fresh one before moving again. */
    private var layoutAtMove: Any? = null

    /** [lift]: how far from its place in the list the card is shown when the finger takes it. */
    fun start(id: String, baseOrder: List<String>, lift: Float = 0f) {
        order = baseOrder
        offset = lift
        draggingId = id
        autoScroll?.cancel()
        autoScroll = scope.launch {
            // One step per screen frame, sized by the time that passed: even at any refresh rate.
            var last = withFrameNanos { it }
            while (isActive && draggingId != null) {
                val now = withFrameNanos { it }
                val step = edgeScroll() * frameShare(now - last)
                last = now
                if (step != 0f) {
                    // A move re-anchors the list (requestScrollToItem), which cancels a scroll in flight: skip that step.
                    val used = try { listState.scrollBy(step) } catch (e: kotlinx.coroutines.CancellationException) {
                        if (!isActive) throw e
                        0f
                    }
                    offset += used
                    checkMove()
                }
            }
        }
    }

    fun drag(dy: Float) {
        if (draggingId == null) return
        offset += dy
        checkMove()
    }

    /** Ends the drag; returns the new order (null if nothing was lifted). */
    fun end(): List<String>? {
        autoScroll?.cancel()
        if (draggingId == null) return null
        draggingId = null
        offset = 0f
        return order
    }

    /** The card under a point of the list (list coordinates), if any. */
    fun idAt(y: Float): String? {
        val item = listState.layoutInfo.visibleItemsInfo.firstOrNull { y >= it.offset && y < it.offset + it.size } ?: return null
        return sections.flatten().firstOrNull { keyOf(it) == item.key }
    }

    private fun info(id: String) = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == keyOf(id) }

    /** Scroll per 60th of a second when the lifted card is held near the top or bottom edge of the list. */
    private fun edgeScroll(): Float {
        val cur = info(draggingId ?: return 0f) ?: return 0f
        val li = listState.layoutInfo
        val zone = (li.viewportEndOffset - li.viewportStartOffset) * 0.12f
        val top = cur.offset + offset
        val bottom = top + cur.size
        val step = when {
            top < li.viewportStartOffset + zone -> -(li.viewportStartOffset + zone - top) * 0.2f
            bottom > li.viewportEndOffset - zone -> (bottom - (li.viewportEndOffset - zone)) * 0.2f
            else -> 0f
        }
        return step.coerceIn(-45f, 45f)
    }

    private fun checkMove() {
        val id = draggingId ?: return
        if (listState.layoutInfo === layoutAtMove) return
        val cur = info(id) ?: return
        val section = sections.firstOrNull { id in it } ?: return
        val top = cur.offset + offset
        val mid = top + cur.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.firstOrNull { t ->
            t.key != cur.key && mid > t.offset && mid < t.offset + t.size && section.any { keyOf(it) == t.key }
        } ?: return
        val targetId = section.first { keyOf(it) == target.key }
        val o = order?.toMutableList() ?: return
        val from = o.indexOf(id)
        val to = o.indexOf(targetId)
        if (from < 0 || to < 0) return
        o.removeAt(from)
        o.add(to, id)
        // Keep the card under the finger: its resting place is now where the target was.
        val newTop = if (target.offset > cur.offset) target.offset + target.size - cur.size else target.offset
        offset = top - newTop
        order = o
        layoutAtMove = listState.layoutInfo
        // The list keeps its first visible item in place; stop it from scrolling when that item moves.
        val first = listState.firstVisibleItemIndex
        if (cur.index == first || target.index == first) {
            // Applied in the next layout pass itself: a launched scrollToItem could be cancelled by the
            // edge auto-scroll, and then the lifted card's slot slid off screen and the card was lost.
            listState.requestScrollToItem(first, listState.firstVisibleItemScrollOffset)
        }
        onMove()
    }
}
