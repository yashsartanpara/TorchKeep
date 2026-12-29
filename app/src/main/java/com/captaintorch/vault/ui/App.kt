@file:OptIn(ExperimentalMaterial3Api::class)

package com.captaintorch.vault.ui

import com.captaintorch.vault.diag.ErrorLog
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.withTimeoutOrNull
import android.provider.DocumentsContract
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.VaultJson
import com.captaintorch.vault.data.VaultRepository
import com.captaintorch.vault.security.AutoLock
import com.captaintorch.vault.security.NumberKeys
import com.captaintorch.vault.security.Session
import com.captaintorch.vault.security.rememberReauth
import com.captaintorch.vault.security.BackupCrypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

sealed interface Screen {
    data object Home : Screen
    data class CreditDetail(val id: String) : Screen
    data class CreditEdit(
        val id: String?,
        val method: CardInput = CardInput.MANUAL,
        /** Read from a photo shared into TorchKeep. */
        val scan: com.captaintorch.vault.parse.ScannedCard? = null,
    ) : Screen
    data class GiftPaste(val text: String, val method: GiftInput? = null) : Screen
    data object Settings : Screen
    data class GiftDetail(val id: String) : Screen
    data class GiftEdit(val id: String?) : Screen
    data object GiftPay : Screen
    data object Security : Screen
    data object Support : Screen
    data object DebugLogs : Screen
    data object PrivacyCheck : Screen
    data object Appearance : Screen
    data class AccountDetail(val id: String) : Screen
    data class AccountEdit(val id: String?, val initial: com.captaintorch.vault.parse.ParsedAccount? = null) : Screen
}

enum class Tab { CREDIT, GIFT, ACCOUNT }

@Composable
fun VaultApp(
    repo: VaultRepository,
    sharedText: String?,
    onSharedConsumed: () -> Unit,
    sharedImage: Uri? = null,
    onSharedImageConsumed: () -> Unit = {},
    onLock: () -> Unit,
    onExternalLaunch: () -> Unit,
    strongBox: Boolean,
    autoLock: AutoLock,
    onAutoLockChange: (AutoLock) -> Unit,
    /** False while the lock screen covers the app: it stays composed so a half-filled form survives. */
    active: Boolean = true,
) {
    val data by repo.data.collectAsState()
    var stack by remember { mutableStateOf(listOf<Screen>(Screen.Home)) }
    var tab by rememberSaveable { mutableStateOf(Tab.CREDIT) }
    /** Credit card just added: the list flies it into place once, then clears this. */
    val modern = isModern
    var capture by remember { mutableStateOf(false) }
    var savedId by remember { mutableStateOf<String?>(null) }
    val destination = remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var newCardId by remember { mutableStateOf<String?>(null) }
    /** "Hide for now" on the privacy warning lasts until the vault locks. */
    var privacyBannerHidden by remember { mutableStateOf(false) }
    var giftCapture by remember { mutableStateOf(false) }
    val commands = remember { HomeCommands() }
    val flight = remember { CardFlight() }
    val dockSlot = remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    val tilt = rememberTilt(active && modern)
    val ctx = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun push(s: Screen) { stack = stack + s }
    fun pop() { if (stack.size > 1) stack = stack.dropLast(1) }
    fun home() { stack = listOf(Screen.Home) }
    fun toast(msg: String) {
        snackbar.currentSnackbarData?.dismiss() // the newest message replaces the last one instead of queueing
        scope.launch { snackbar.showSnackbar(msg) }
    }
    val accessibility = androidx.compose.ui.platform.LocalAccessibilityManager.current
    /** The removed cards live only in this message: it goes, and they go, after a few seconds or when the vault locks. */
    fun undoable(msg: String, restore: () -> Unit) {
        snackbar.currentSnackbarData?.dismiss()
        val time = accessibility?.calculateRecommendedTimeoutMillis(6000, true, true, true) ?: 6000
        scope.launch {
            val answer = withTimeoutOrNull(time) { snackbar.showSnackbar(msg, "Undo", duration = SnackbarDuration.Indefinite) }
            if (answer == SnackbarResult.ActionPerformed) restore()
        }
    }
    fun removeCredit(id: String) {
        val gone = data.creditCards.withIndex().filter { it.value.id == id }
        repo.deleteCredit(id)
        if (!modern) toast("Card deleted")
        else undoable("Card deleted") { repo.update { v -> v.copy(creditCards = v.creditCards.putBack(gone) { it.id }) } }
    }
    fun removeAccount(id: String) {
        val gone = data.bankAccounts.withIndex().filter { it.value.id == id }
        repo.deleteAccount(id)
        if (!modern) toast("Account deleted")
        else undoable("Account deleted") { repo.update { v -> v.copy(bankAccounts = v.bankAccounts.putBack(gone) { it.id }) } }
    }
    fun removeGifts(ids: Set<String>) {
        val gone = data.giftCards.withIndex().filter { it.value.id in ids }
        repo.deleteGifts(ids)
        if (modern) undoable(if (gone.size == 1) "Gift card deleted" else "${gone.size} gift cards deleted") {
            repo.update { v -> v.copy(giftCards = v.giftCards.putBack(gone) { it.id }) }
        }
    }
    val ignition = LocalIgnition.current
    val appearance = LocalAppearance.current
    SideEffect { LauncherIcon.hold = stack.size > 1 }
    var tour by remember { mutableStateOf(false) }
    val tourReady = active && modern && appearance.tourDue && ignition.apply == null && stack.size == 1 && sharedText == null && sharedImage == null && !capture && !giftCapture
    LaunchedEffect(tourReady) {
        if (tourReady) { delay(700); tour = true } // the new home screen is seen first
    }
    fun goModern() = ignition.start { appearance.switchExperience(true); home() }
    val focus = LocalFocusManager.current
    LaunchedEffect(stack.size) { focus.clearFocus() }

    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(active) {
        if (!active) {
            focus.clearFocus(force = true)
            keyboard?.hide()
            capture = false
            giftCapture = false
            if (modern) snackbar.currentSnackbarData?.dismiss() // may hold a deleted card for Undo
            savedId = null
            privacyBannerHidden = false
            // Only forms are kept under the lock: a card's details page on top is closed. One under an
            // edit form stays, since changing the stack below would rebuild the form, empty.
            stack = stack.dropLastWhile { it is Screen.CreditDetail || it is Screen.GiftDetail }
        }
    }

    LaunchedEffect(sharedText, active) {
        if (sharedText != null && active) {
            // Account details (an IFSC and an account number) open the account form; anything else is read for gift cards
            val account = com.captaintorch.vault.parse.AccountTextParser.parse(sharedText)
                ?.takeIf { com.captaintorch.vault.parse.GiftCardParser.parse(sharedText).cards.isEmpty() }
            if (account != null) {
                tab = Tab.ACCOUNT
                stack = listOf(Screen.Home, Screen.AccountEdit(null, account))
            } else {
                tab = Tab.GIFT
                stack = listOf(Screen.Home, Screen.GiftPaste(sharedText))
            }
            onSharedConsumed()
        }
    }
    val appCtx = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(sharedImage, active) {
        val uri = sharedImage ?: return@LaunchedEffect
        if (!active) return@LaunchedEffect
        toast("Reading the photo…")
        val lines = runCatching { withContext(Dispatchers.Default) { com.captaintorch.vault.parse.CardScanner.readLines(appCtx, uri) } }
            .onFailure { if (it !is kotlinx.coroutines.CancellationException) ErrorLog.record(appCtx, "Shared photo", it) }.getOrNull()
        ensureActive() // locked meanwhile: read again after unlocking
        onSharedImageConsumed() // only now: this effect starts over, and would stop the reading, when the photo changes
        if (lines == null) { toast("Couldn't open that photo. Try sharing it again."); return@LaunchedEffect }
        when (val found = com.captaintorch.vault.parse.SharedPhoto.classify(lines)) {
            is com.captaintorch.vault.parse.SharedPhoto.Found.Gift -> { tab = Tab.GIFT; stack = listOf(Screen.Home, Screen.GiftPaste(found.text)) }
            is com.captaintorch.vault.parse.SharedPhoto.Found.Card -> { tab = Tab.CREDIT; stack = listOf(Screen.Home, Screen.CreditEdit(null, scan = found.scan)) }
            is com.captaintorch.vault.parse.SharedPhoto.Found.Account -> { tab = Tab.ACCOUNT; stack = listOf(Screen.Home, Screen.AccountEdit(null, found.account)) }
            null -> toast("No gift card, card number or account details found in that photo.")
        }
    }
    BackHandler(enabled = active && stack.size > 1) { pop() }

    ModalBackdrop {
        Box(Modifier.fillMaxSize()) {
            val pages = updateTransition(stack, label = "pages")
            // Home stays alive under the pages, so scroll position, search and filters are still there on return.
            val covered = pages.currentState.size > 1 && pages.targetState.size > 1
            // A card's details grow out of the card itself, so the list underneath stays put for them.
            fun detailId(s: List<Screen>) = if (!modern) null else when (val d = s.getOrNull(1)) {
                is Screen.CreditDetail -> d.id
                is Screen.GiftDetail -> d.id
                else -> null
            }
            val shownId = detailId(pages.targetState) ?: detailId(pages.currentState)
            SideEffect { if (flight.id != shownId) flight.id = shownId }
            val drift by pages.animateFloat({ tween(if (targetState.size > 1) 340 else 280, easing = Motion.page) }, label = "drift") {
                if (it.size > 1 && detailId(it) == null) 1f else 0f
            }
            Box(
                (if (covered) Modifier.fillMaxSize().drawWithContent { }.clearAndSetSemantics { } else Modifier.fillMaxSize())
                    .graphicsLayer { translationX = -size.width * 0.2f * drift },
            ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalWalletMotion provides (stack.size == 1), LocalSavedDestination provides destination,
                    LocalCardFlight provides flight, LocalDockSlot provides dockSlot, LocalTilt provides tilt) {
                    HomeScreen(
                        repo = repo, tab = tab, onTab = { tab = it }, commands = commands, onSettings = { push(Screen.Settings) },
                        onDeleteCredit = ::removeCredit, onDeleteGifts = ::removeGifts,
                        onLock = onLock, onExternalLaunch = onExternalLaunch, onToast = ::toast,
                        autoLock = autoLock, onAutoLockChange = onAutoLockChange,
                        onAppearance = { push(Screen.Appearance) },
                        onSecurity = { push(Screen.Security) },
                        onSupport = { push(Screen.Support) },
                        onDebugLogs = { push(Screen.DebugLogs) },
                        onPrivacyCheck = { push(Screen.PrivacyCheck) },
                        privacyBannerHidden = privacyBannerHidden,
                        onHidePrivacyBanner = { privacyBannerHidden = true },
                        onModern = ::goModern,
                        onAddCredit = { if (modern) capture = true else push(Screen.CreditEdit(null)) },
                        onOpenCredit = { push(Screen.CreditDetail(it)) },
                        onEditCredit = { push(Screen.CreditEdit(it)) },
                        onAddGift = { if (modern) giftCapture = true else push(Screen.GiftPaste("")) },
                        onOpenGift = { push(Screen.GiftDetail(it)) },
                        onEditGift = { push(Screen.GiftEdit(it)) },
                        onPayGift = { push(Screen.GiftPay) },
                        onAddAccount = { push(Screen.AccountEdit(null)) },
                        onOpenAccount = { push(Screen.AccountDetail(it)) },
                        onEditAccount = { push(Screen.AccountEdit(it)) },
                        onDeleteAccount = ::removeAccount,
                        newCardId = newCardId,
                        onNewCardShown = { newCardId = null },
                    )
                }
            }
            pages.AnimatedContent(
                Modifier.fillMaxSize(),
                contentKey = { it.size to it.last() },
                transitionSpec = {
                    // The upper page slides over the one below, which drifts a little the same way; Back is the reverse, slightly quicker.
                    val forward = targetState.size >= initialState.size
                    // The page animates itself: see flightTarget and pageReveal.
                    if (minOf(targetState.size, initialState.size) == 1 && (detailId(targetState) ?: detailId(initialState)) != null &&
                        maxOf(targetState.size, initialState.size) == 2
                    ) {
                        val still = EnterTransition.None togetherWith ExitTransition.KeepUntilTransitionsFinished
                        still.targetContentZIndex = targetState.size.toFloat()
                        return@AnimatedContent still using null
                    }
                    val move = tween<IntOffset>(if (forward) 340 else 280, easing = Motion.page)
                    val change = if (forward) slideInHorizontally(move) { it } togetherWith slideOutHorizontally(move) { -it / 5 }
                    else slideInHorizontally(move) { -it / 5 } togetherWith slideOutHorizontally(move) { it }
                    change.targetContentZIndex = targetState.size.toFloat()
                    change using null
                },
            ) { here ->
                // A page that is already leaving ignores further taps on Back.
                fun close() { if (here == stack) pop() }
                val overHome = here.size == 2 && detailId(here) != null && minOf(pages.currentState.size, pages.targetState.size) == 1
                val reveal = if (here.size == 2 && detailId(here) != null) rememberReveal(overHome) else null
                androidx.compose.runtime.CompositionLocalProvider(LocalPageReveal provides reveal, LocalCardFlight provides flight, LocalTilt provides tilt) {
                when (val s = here.last()) {
                    Screen.Home -> Unit

                    is Screen.CreditDetail -> Held(data.creditCards.find { it.id == s.id }, ::close) { card ->
                        CreditDetailScreen(
                            card = card, onBack = ::close, onEdit = { push(Screen.CreditEdit(card.id)) },
                            onDelete = { removeCredit(card.id); close() },
                            onSaveNotes = { n -> repo.upsertCredit(card.copy(notes = n)) },
                            onTogglePin = { repo.upsertCredit(card.copy(pinned = !card.pinned)) },
                            onExternalLaunch = onExternalLaunch,
                        )
                    }

                    is Screen.CreditEdit -> {
                        // As they were when the form opened. Other cards only as salted hashes of their numbers:
                        // the form can stay alive under the lock screen.
                        val existing = remember { s.id?.let { id -> data.creditCards.find { it.id == id } } }
                        val taken = remember { NumberKeys.setOf(data.creditCards.filter { it.id != s.id }.map { it.number }) }
                        CreditEditScreen(
                            existing = existing,
                            method = s.method,
                            recentBanks = data.creditCards.sortedByDescending { it.addedAt }.map { it.bank }.filter { it.isNotBlank() }.distinct().take(4),
                            takenNumbers = taken,
                            savedHolders = data.savedHolders,
                            onBack = ::close,
                            onSave = { card, saveHolder ->
                                if (here == stack) {
                                    val isNew = data.creditCards.none { it.id == card.id }
                                    repo.upsertCredit(card, saveHolder)
                                    if (isNew) { tab = Tab.CREDIT; newCardId = card.id }
                                    close()
                                    if (isNew && modern) {
                                        destination.value = null
                                        savedId = card.id
                                    } else toast("Card saved")
                                }
                            },
                            onExternalLaunch = onExternalLaunch,
                            initialScan = s.scan,
                        )
                    }

                    is Screen.GiftPaste -> GiftPasteScreen(
                        initialText = s.text, method = s.method,
                        existingNumbers = remember { NumberKeys.setOf(data.giftCards.map { it.cardNumber }) },
                        ownBrands = remember { data.giftCards.map { it.brand }.distinct() },
                        creditTitles = remember { data.creditCards.map { it.title }.distinct() },
                        onExternalLaunch = onExternalLaunch,
                        onBack = ::close,
                        onManual = { if (here == stack) stack = stack.dropLast(1) + Screen.GiftEdit(null) },
                        onSave = { cards ->
                            if (here == stack) {
                                val r = repo.addGifts(cards); tab = Tab.GIFT; home()
                                fun n(k: Int) = "$k gift card${if (k == 1) "" else "s"}"
                                toast(
                                    listOfNotNull(
                                        r.added.takeIf { it > 0 }?.let { "Saved ${n(it)}" },
                                        r.updated.takeIf { it > 0 }?.let { "updated ${n(it)} already saved" },
                                        r.skipped.takeIf { it > 0 }?.let { "skipped $it already saved" },
                                    ).joinToString(", ").replaceFirstChar { it.uppercase() }.ifEmpty { "Already saved" },
                                )
                            }
                        },
                    )

                    is Screen.GiftDetail -> Held(data.giftCards.find { it.id == s.id }, ::close) { card ->
                        GiftDetailScreen(
                            card = card, onBack = ::close, onEdit = { push(Screen.GiftEdit(card.id)) },
                            onToggleUsed = { repo.upsertGift(card.copy(used = !card.used)) },
                            onDelete = { removeGifts(setOf(card.id)); close(); if (!modern) toast("Gift card deleted") },
                            onSaveNotes = { n -> repo.upsertGift(card.copy(notes = n)) },
                            onUpdate = { repo.upsertGift(it) },
                            onExternalLaunch = onExternalLaunch,
                        )
                    }

                    Screen.GiftPay -> GiftPayScreen(
                        cards = data.giftCards,
                        onBack = ::close,
                        onSave = { cards, msg -> if (here == stack) { repo.upsertGifts(cards); close(); toast(msg) } },
                    )

                    is Screen.GiftEdit -> GiftEditScreen(
                        existing = remember { s.id?.let { id -> data.giftCards.find { it.id == id } } },
                        ownBrands = remember { data.giftCards.map { it.brand }.distinct() },
                        creditTitles = remember { data.creditCards.map { it.title }.distinct() },
                        // As they were when the form opened: a card saved here must not be reported as its own duplicate.
                        otherNumbers = remember { NumberKeys.setOf(data.giftCards.filter { it.id != s.id }.map { it.cardNumber }) },
                        onBack = ::close,
                        onSave = { if (here == stack) { repo.upsertGift(it); tab = Tab.GIFT; close(); toast("Gift card saved") } },
                    )

                    is Screen.AccountDetail -> Held(data.bankAccounts.find { it.id == s.id }, ::close) { account ->
                        AccountDetailScreen(
                            account = account, onBack = ::close, onEdit = { push(Screen.AccountEdit(account.id)) },
                            onDelete = { removeAccount(account.id); close() },
                            onExternalLaunch = onExternalLaunch,
                        )
                    }

                    is Screen.AccountEdit -> AccountEditScreen(
                        existing = remember { s.id?.let { id -> data.bankAccounts.find { it.id == id } } },
                        // As they were when the form opened: an account saved here must not be reported as its own duplicate.
                        otherKeys = remember { data.bankAccounts.filter { it.id != s.id }.map { it.key }.toSet() },
                        savedHolders = data.savedHolders,
                        onBack = ::close,
                        onSave = { if (here == stack) { repo.upsertAccount(it); tab = Tab.ACCOUNT; close(); toast("Account saved") } },
                        initial = s.initial,
                    )

                    Screen.Security -> SecurityScreen(strongBox = strongBox, onBack = ::close)
                    Screen.Support -> SupportScreen(onBack = ::close, onExternalLaunch = onExternalLaunch, onToast = ::toast)
                    Screen.DebugLogs -> DebugLogScreen(onBack = ::close, onExternalLaunch = onExternalLaunch, onToast = ::toast)
                    Screen.PrivacyCheck -> PrivacyCheckScreen(onBack = ::close, onToast = ::toast)
                    Screen.Appearance -> AppearanceScreen(onBack = ::close, onModern = ::goModern)
                    Screen.Settings -> {
                        val ripple = LocalThemeRipple.current
                        val look = LocalAppearance.current
                        val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
                        SettingsScreen(
                            commands, autoLock.label, remember(focused, here == stack) { PrivacyCheck.pending(ctx).size }, onBack = ::close,
                            onAppearance = { push(Screen.Appearance) }, onSecurity = { push(Screen.Security) },
                            onPrivacyCheck = { push(Screen.PrivacyCheck) }, onDebugLogs = { push(Screen.DebugLogs) },
                            onSupport = { push(Screen.Support) },
                            onReport = { if (openBugReport(ctx)) onExternalLaunch() else toast("No email app found. Write to $SUPPORT_EMAIL") },
                            onClassic = { scope.launch { ripple.change { look.switchExperience(false); home() } } },
                            onTour = { home(); tour = true },
                        )
                    }
                }
                }
            }

            if (!modern) ExperienceInvite(active && stack.size == 1 && sharedText == null && sharedImage == null, ::goModern)
            if (modern) {
                fun end() { tour = false; appearance.tourDone() }
                QuickTour(
                    tour && active && stack.size == 1, empty = data.creditCards.isEmpty() && data.giftCards.isEmpty(),
                    onSkip = { end(); toast("The tour is in Settings if you want it later") },
                    onDone = ::end, onAdd = { end(); tab = Tab.CREDIT; capture = true },
                )
            }
            if (active && stack.size == 1) {
                if (capture) CaptureSheet({ capture = false }) { method ->
                    capture = false
                    push(Screen.CreditEdit(null, method))
                }
                if (giftCapture) GiftCaptureSheet({ giftCapture = false }) { method ->
                    giftCapture = false
                    push(if (method == GiftInput.MANUAL) Screen.GiftEdit(null) else Screen.GiftPaste("", method))
                }
                savedId?.let { id ->
                    data.creditCards.find { it.id == id }?.let { card ->
                        SavedCard(card, destination) { savedId = null }
                    }
                }
            }
            SnackbarHost(
                snackbar,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = if (stack.size == 1) 156.dp else 88.dp),
            ) { d -> ToastPill(d.visuals.message, d.visuals.actionLabel, d::performAction) }
            if (modern && active) NoticeHost(Modifier.align(Alignment.TopCenter).statusBarsPadding())
        }
    }
}
@Composable
private fun HomeScreen(
    repo: VaultRepository,
    tab: Tab,
    onTab: (Tab) -> Unit,
    onLock: () -> Unit,
    onExternalLaunch: () -> Unit,
    onToast: (String) -> Unit,
    autoLock: AutoLock,
    onAutoLockChange: (AutoLock) -> Unit,
    onAppearance: () -> Unit,
    onSecurity: () -> Unit,
    onSupport: () -> Unit,
    onDebugLogs: () -> Unit,
    onPrivacyCheck: () -> Unit,
    privacyBannerHidden: Boolean,
    onHidePrivacyBanner: () -> Unit,
    onModern: () -> Unit,
    onAddCredit: () -> Unit,
    onOpenCredit: (String) -> Unit,
    onEditCredit: (String) -> Unit,
    onAddGift: () -> Unit,
    onOpenGift: (String) -> Unit,
    onEditGift: (String) -> Unit,
    onPayGift: () -> Unit = {},
    onAddAccount: () -> Unit = {},
    onOpenAccount: (String) -> Unit = {},
    onEditAccount: (String) -> Unit = {},
    onDeleteAccount: (String) -> Unit = {},
    newCardId: String? = null,
    onNewCardShown: () -> Unit = {},
    commands: HomeCommands,
    onSettings: () -> Unit,
    onDeleteCredit: (String) -> Unit,
    onDeleteGifts: (Set<String>) -> Unit,
) {
    val data by repo.data.collectAsState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var menu by remember { mutableStateOf(false) }
    var showAutoLock by remember { mutableStateOf(false) }
    val look = LocalAppearance.current
    val ripple = LocalThemeRipple.current
    val systemDark = isSystemInDarkTheme()
    val dark = LocalVaultExtras.current.dark
    val focused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    val privacyIssues = remember(focused) { if (PrivacyCheck.bannerOn(ctx)) PrivacyCheck.pending(ctx).size else 0 }

    // ── Backup export / import ──
    var exportPass by remember { mutableStateOf<CharArray?>(null) }
    val reauth = rememberReauth(onExternalLaunch)
    var askExportPass by remember { mutableStateOf(false) }
    var importUri by remember { mutableStateOf<Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    // The vault locked while the file picker was open, so nothing was saved: say so after the next unlock.
    var exportInterrupted by remember { mutableStateOf(false) }
    val active = LocalVaultActive.current
    LaunchedEffect(active, exportInterrupted) {
        if (!active) {
            exportPass?.fill('\u0000')
            exportPass = null
        } else if (exportInterrupted) {
            exportInterrupted = false
            onToast("Backup not saved because the vault locked. Export it again.")
        }
    }

    val createDoc = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val pass = exportPass
        exportPass = null
        if (uri == null) { pass?.fill('\u0000'); return@rememberLauncherForActivityResult }
        // Locked while the picker was open: stop before touching the file, which may be an older, good backup.
        if (pass == null || !Session.isOpen) {
            pass?.fill('\u0000')
            exportInterrupted = true
            scope.launch { withContext(Dispatchers.IO) { deleteIfEmpty(ctx, uri) } }
            return@rememberLauncherForActivityResult
        }
        busy = true
        scope.launch {
            val ok = runCatching {
                val plain = repo.plainJsonForBackup()
                val blob = try {
                    withContext(Dispatchers.Default) { BackupCrypto.encrypt(pass, plain) }
                } finally {
                    plain.fill(0); pass.fill('\u0000')
                }
                withContext(Dispatchers.IO) {
                    ctx.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(blob) }
                }
            }.onFailure { e -> ErrorLog.record(ctx, "Export backup", e) }.isSuccess
            busy = false
            onToast(if (ok) "Encrypted backup saved" else "Backup failed")
        }
    }
    val openDoc = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importUri = uri
    }

    SideEffect {
        commands.autoLock = { showAutoLock = true }
        commands.export = { reauth.confirm("Export backup") { askExportPass = true } }
        commands.import = { onExternalLaunch(); openDoc.launch(arrayOf("*/*")) }
    }

    VaultScaffold(
        floatingDock = true,
        topBar = {
          Column {
            VaultTopBar(
                title = {
                    val total = data.creditCards.size + data.giftCards.size
                    val accounts = data.bankAccounts.size
                    if (look.modern) GlassTitle() else CapTextScale(1.15f) { Column {
                        Text("TorchKeep", style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                        Text(
                            (if (total == 1) "1 card" else "$total cards") +
                                (if (accounts == 0) "" else if (accounts == 1) ", 1 account" else ", $accounts accounts") + " stored",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                        )
                    } }
                },
                actions = {
                    Row(if (look.modern) Modifier.glass() else Modifier) {
                        IconButton(onClick = { scope.launch { ripple.change { look.toggleActive(systemDark) } } }) {
                            Crossfade(dark, animationSpec = Motion.std(200), label = "theme") { d ->
                                if (d) Icon(Icons.Rounded.LightMode, "Switch to ${if (look.modern) "Light" else look.light.label} theme")
                                else Icon(Icons.Rounded.DarkMode, "Switch to ${if (look.modern) "Dark" else look.dark.label} theme")
                            }
                        }
                        IconButton(onClick = onLock) { Icon(Icons.Rounded.Lock, "Lock now") }
                        IconButton(onClick = { if (look.modern) onSettings() else menu = true }) { if (look.modern) Icon(Icons.Rounded.Settings, "Settings") else Icon(Icons.Rounded.MoreVert, "More") }
                    }
                    VaultMenu(menu, { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (look.modern) "Appearance & layout" else "Appearance") },
                            leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                            onClick = { menu = false; onAppearance() },
                        )
                        DropdownMenuItem(
                            text = { Text(if (look.modern) "Use Classic layout" else "Use Glass layout") },
                            leadingIcon = { Icon(Icons.Rounded.Settings, null) },
                            onClick = { menu = false; if (look.modern) scope.launch { ripple.change { look.switchExperience(false) } } else onModern() },
                        )
                        if (!look.modern) DropdownMenuItem(
                            text = { Text("Quick tour of Glass") },
                            leadingIcon = { Icon(Icons.Rounded.Swipe, null) },
                            // Switches to Glass, where the tour starts on its home screen
                            onClick = { menu = false; look.replayTour(); onModern() },
                        )
                        DropdownMenuItem(
                            text = { Text("Auto-lock") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            onClick = { menu = false; showAutoLock = true },
                        )
                        DropdownMenuItem(
                            text = { Text("Export encrypted backup") },
                            leadingIcon = { Icon(Icons.Rounded.Backup, null) },
                            // A fresh fingerprint or screen lock first: the open vault alone isn't enough to export everything
                            onClick = { menu = false; reauth.confirm("Export backup") { askExportPass = true } },
                        )
                        DropdownMenuItem(
                            text = { Text("Import backup") },
                            leadingIcon = { Icon(Icons.Rounded.Restore, null) },
                            onClick = { menu = false; onExternalLaunch(); openDoc.launch(arrayOf("*/*")) },
                        )
                        DropdownMenuItem(
                            text = { Text("How your data is protected") },
                            leadingIcon = { Icon(Icons.Rounded.Shield, null) },
                            onClick = { menu = false; onSecurity() },
                        )
                        DropdownMenuItem(
                            text = { Text("Phone security check") },
                            leadingIcon = { Icon(Icons.Rounded.Warning, null) },
                            onClick = { menu = false; onPrivacyCheck() },
                        )
                        DropdownMenuItem(
                            text = { Text("Report a bug") },
                            leadingIcon = { Icon(Icons.Rounded.BugReport, null) },
                            onClick = {
                                menu = false
                                if (openBugReport(ctx)) onExternalLaunch()
                                else onToast("No email app found. Write to $SUPPORT_EMAIL")
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Debug logs") },
                            leadingIcon = { Icon(Icons.Rounded.Description, null) },
                            onClick = { menu = false; onDebugLogs() },
                        )
                        DropdownMenuItem(
                            text = { Text("Support TorchKeep") },
                            leadingIcon = { Icon(Icons.Rounded.Favorite, null) },
                            onClick = { menu = false; onSupport() },
                        )
                    }
                },
            )
            if (privacyIssues > 0 && !privacyBannerHidden) {
                PrivacyBanner(privacyIssues, onReview = onPrivacyCheck, onHide = onHidePrivacyBanner)
            }
          }
        },
        bottomBar = {
            if (look.modern) {
                val add = when (tab) {
                    Tab.CREDIT -> onAddCredit.takeIf { data.creditCards.isNotEmpty() }
                    Tab.GIFT -> onAddGift.takeIf { data.giftCards.isNotEmpty() }
                    Tab.ACCOUNT -> onAddAccount.takeIf { data.bankAccounts.isNotEmpty() }
                }
                // Several cards selected: their actions take the dock's place.
                AnimatedContent(LocalDockSlot.current.value, contentKey = { it != null }, label = "dock", transitionSpec = {
                    (slideInVertically(Motion.panel()) { it / 2 } + fadeIn(Motion.std(200))) togetherWith
                        (slideOutVertically(Motion.std(180)) { it / 2 } + fadeOut(Motion.std(120))) using null
                }) { slot -> if (slot == null) GlassDock(tab, onTab, add) else DockBar(slot) }
            } else key(LocalVaultExtras.current) { NavigationBar(containerColor = MaterialTheme.colorScheme.background, tonalElevation = 0.dp) {
                val cs = MaterialTheme.colorScheme
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = cs.onPrimaryContainer, selectedTextColor = cs.onSurface,
                    indicatorColor = cs.primaryContainer,
                    unselectedIconColor = cs.onSurfaceVariant, unselectedTextColor = cs.onSurfaceVariant,
                )
                NavigationBarItem(
                    selected = tab == Tab.CREDIT, onClick = { onTab(Tab.CREDIT) }, colors = itemColors,
                    icon = { Icon(Icons.Rounded.CreditCard, null) }, label = { Text("Cards") },
                )
                NavigationBarItem(
                    selected = tab == Tab.GIFT, onClick = { onTab(Tab.GIFT) }, colors = itemColors,
                    icon = { Icon(Icons.Rounded.CardGiftcard, null) }, label = { Text("Gift cards") },
                )
                NavigationBarItem(
                    selected = tab == Tab.ACCOUNT, onClick = { onTab(Tab.ACCOUNT) }, colors = itemColors,
                    icon = { Icon(Icons.Rounded.AccountBalance, null) }, label = { Text("Accounts") },
                )
            } }
        },
    ) { pad ->
        // Both lists stay alive, so each keeps its scroll position and search.
        TabPane(tab == Tab.CREDIT, -1) {
            CreditListContent(
                data.creditCards, pad, onAddCredit, onOpenCredit,
                onEdit = onEditCredit,
                onDelete = onDeleteCredit,
                onTogglePin = { repo.upsertCredit(it.copy(pinned = !it.pinned)) },
                onReorder = { repo.reorderCredit(it) },
                onExternalLaunch = onExternalLaunch,
                newCardId = newCardId, onNewCardShown = onNewCardShown,
            )
        }
        TabPane(tab == Tab.GIFT, 1) {
            GiftListContent(
                data.giftCards, pad, onAddGift, onOpenGift,
                onTogglePin = { repo.upsertGift(it.copy(pinned = !it.pinned)) },
                onPay = onPayGift, onEdit = onEditGift,
                onUpdate = { repo.upsertGifts(it) },
                onDelete = onDeleteGifts,
                onRemindersChanged = { repo.resyncReminders() },
                onExternalLaunch = onExternalLaunch,
                onToast = onToast,
                active = tab == Tab.GIFT,
            )
        }
        TabPane(tab == Tab.ACCOUNT, 1) {
            AccountListContent(
                data.bankAccounts, pad, onAddAccount, onOpenAccount,
                onEdit = onEditAccount, onDelete = onDeleteAccount,
                onTogglePin = { repo.upsertAccount(it.copy(pinned = !it.pinned)) },
                onExternalLaunch = onExternalLaunch,
            )
        }
    }

    VaultDialog(
        showAutoLock, { showAutoLock = false }, "Auto-lock",
        buttons = { TextButton(onClick = { showAutoLock = false }) { Text("Close") } },
    ) {
        Text(
            "Choose when to lock after leaving TorchKeep. Turning off the screen always locks the vault, even if your phone locks later.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(Modifier.selectableGroup()) {
            AutoLock.entries.forEach { mode ->
                Row(
                    Modifier.fillMaxWidth().selectable(
                        selected = mode == autoLock,
                        role = Role.RadioButton,
                        onClick = {
                            onAutoLockChange(mode)
                            showAutoLock = false
                        },
                    ).padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VaultRadio(mode == autoLock)
                    Spacer(Modifier.width(12.dp))
                    Text(mode.label)
                }
            }
        }
    }

    PassphraseDialog(
        open = askExportPass,
        title = "Encrypt backup",
        message = "Pick a passphrase of at least ${BackupCrypto.MIN_PASSPHRASE} characters. The backup file is useless without it and it can't be recovered, so store it somewhere safe.",
        confirmLabel = "Choose file",
        needsConfirm = true,
        onDismiss = { askExportPass = false },
        onConfirm = { pass ->
            askExportPass = false
            exportPass = pass.toCharArray()
            onExternalLaunch()
            createDoc.launch("torchkeep-backup-${LocalDate.now()}.torchkeep")
        },
    )

    var importError by remember(importUri) { mutableStateOf<String?>(null) }
    PassphraseDialog(
        open = importUri != null,
        title = "Import backup",
        message = "Enter the passphrase used when this backup was made. Cards already in the vault are skipped.",
        confirmLabel = if (busy) "Importing…" else "Import",
        needsConfirm = false,
        error = importError,
        // Older backups may use a passphrase shorter than today's export minimum, so
        // imports only require a non-empty passphrase.
        minLength = 1,
        busy = busy,
        onDismiss = { if (!busy) importUri = null },
        onConfirm = { pass ->
            val uri = importUri
            if (uri != null && !busy) {
                busy = true
                importError = null
                scope.launch {
                    val result = runCatching {
                        val blob = withContext(Dispatchers.IO) {
                            ctx.contentResolver.openInputStream(uri)!!.use { input ->
                                val out = java.io.ByteArrayOutputStream()
                                val buf = ByteArray(16 * 1024)
                                var total = 0
                                while (true) {
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    total += n
                                    if (total > BackupCrypto.MAX_BACKUP_BYTES) throw BackupCrypto.BackupTooLargeException()
                                    out.write(buf, 0, n)
                                }
                                out.toByteArray()
                            }
                        }
                        val chars = pass.toCharArray()
                        val plain = try {
                            withContext(Dispatchers.Default) { BackupCrypto.decrypt(chars, blob) }
                        } finally {
                            chars.fill('\u0000')
                        }
                        val incoming = VaultJson.decode(String(plain, Charsets.UTF_8))
                        plain.fill(0)
                        var added = Triple(0, 0, 0)
                        repo.update { current ->
                            val m = current.mergeFrom(incoming)
                            added = Triple(m.cards, m.gifts, m.accounts)
                            m.data
                        }
                        added
                    }
                    busy = false
                    result.onSuccess { (cc, gc, ac) ->
                        importUri = null
                        fun n(k: Int, what: String) = "$k $what${if (k == 1) "" else "s"}"
                        onToast(
                            if (cc + gc + ac == 0) "Nothing new in this backup. Everything is already here."
                            else "Imported " + listOfNotNull(
                                n(cc, "bank card"), n(gc, "gift card"), ac.takeIf { it > 0 }?.let { n(it, "bank account") },
                            ).let { if (it.size == 3) "${it[0]}, ${it[1]} and ${it[2]}" else it.joinToString(" and ") },
                        )
                    }.onFailure { e ->
                        if (e !is BackupCrypto.WrongPassphraseException && e !is BackupCrypto.NotABackupException) ErrorLog.record(ctx, "Import backup", e)
                        importError = when (e) {
                            is BackupCrypto.WrongPassphraseException -> "Wrong passphrase"
                            is BackupCrypto.NotABackupException -> "That file isn't a TorchKeep backup"
                            is BackupCrypto.BackupTooLargeException -> "That file is too large to be a TorchKeep backup"
                            is java.io.IOException, is SecurityException -> "The file couldn't be opened. Choose it again."
                            else -> "This backup is damaged and can't be read"
                        }
                    }
                }
            }
        },
    )

    VaultDialog(busy && importUri == null, {}, "Encrypting backup") {
        LinearProgressIndicator(
            Modifier.fillMaxWidth().padding(vertical = 8.dp).height(4.dp),
            trackColor = LocalVaultExtras.current.fill,
        )
    }
}

/** Undo: returns [removed] cards to the places they had, skipping any that are already back. */
internal fun <T> List<T>.putBack(removed: List<IndexedValue<T>>, id: (T) -> String): List<T> = toMutableList().apply {
    removed.forEach { (at, card) -> if (none { id(it) == id(card) }) add(at.coerceAtMost(size), card) }
}

/** Drives a details page opening over the list. At rest, and under a form, everything is simply in place. */
@Composable
private fun AnimatedContentScope.rememberReveal(moving: Boolean): PageReveal {
    val hero = transition.animateFloat({
        // Not a spring: over a whole page even a tiny overshoot, or its cut-off end, reads as a bounce.
        tween(if (targetState == EnterExitState.Visible) 360 else 320, easing = Motion.glide)
    }, label = "hero") { if (it == EnterExitState.Visible) 1f else 0f }
    val rest = transition.animateFloat({
        if (targetState == EnterExitState.Visible) tween(300, 40, Motion.out) else tween(200, easing = Motion.out)
    }, label = "rest") { if (it == EnterExitState.Visible) 1f else 0f }
    val live = rememberUpdatedState(moving)
    return remember(hero, rest) {
        PageReveal(derivedStateOf { if (live.value) hero.value else 1f }, derivedStateOf { if (live.value) rest.value else 1f })
    }
}

/** Removes the empty file the picker made for a backup that was never written. A file with anything in it is kept. */
private fun deleteIfEmpty(ctx: Context, uri: Uri) {
    runCatching {
        val size = ctx.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize }
        if (size == 0L) DocumentsContract.deleteDocument(ctx.contentResolver, uri)
    }
}

/** One of the two home lists. The hidden one is kept but not placed, so it can't be seen, touched or read aloud. */
@Composable
private fun TabPane(visible: Boolean, side: Int, content: @Composable () -> Unit) {
    val alpha by animateFloatAsState(if (visible) 1f else 0f, Motion.std(if (visible) 180 else 90), label = "tab")
    val modern = isModern
    val shown = visible || alpha > 0f
    Box(
        Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha; if (modern) translationX = (1f - alpha) * side * 56.dp.toPx() }
            .layout { m, c -> val p = m.measure(c); layout(p.width, p.height) { if (shown) p.place(0, 0) } },
    ) {
        val moving = LocalWalletMotion.current && visible
        androidx.compose.runtime.CompositionLocalProvider(LocalWalletMotion provides moving, content = content)
    }
}

@Composable
private fun ToastPill(message: String, action: String? = null, onAction: () -> Unit = {}) {
    if (isModern) {
        NoticePill(message, null, null, null, action, onAction = onAction)
        return
    }
    Surface(
        shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.inverseSurface, contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 4.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(message, Modifier.padding(horizontal = 18.dp, vertical = 12.dp), style = MaterialTheme.typography.bodyMedium)
            if (action != null) TextButton(onAction) {
                Text(action, color = MaterialTheme.colorScheme.inverseOnSurface, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun PassphraseDialog(
    open: Boolean,
    title: String,
    message: String,
    confirmLabel: String,
    needsConfirm: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    error: String? = null,
    minLength: Int = BackupCrypto.MIN_PASSPHRASE,
    busy: Boolean = false,
) {
    var pass by remember(open) { mutableStateOf("") }
    var again by remember(open) { mutableStateOf("") }
    var show by remember(open) { mutableStateOf(false) }
    val longEnough = pass.length >= minLength
    val matches = !needsConfirm || pass == again
    val ready = longEnough && matches && !busy
    val hidden = if (show) VisualTransformation.None else PasswordVisualTransformation()
    VaultDialog(
        open, onDismiss, title,
        buttons = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel") }
            PrimaryButton(onClick = { onConfirm(pass) }, enabled = ready) { Text(confirmLabel) }
        },
    ) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        VaultField(
            pass, { pass = it }, Modifier.fillMaxWidth(), label = { Text("Passphrase") }, singleLine = true,
            visualTransformation = hidden,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (needsConfirm) ImeAction.Next else ImeAction.Done),
            keyboardActions = if (needsConfirm) KeyboardActions.Default else KeyboardActions(onDone = { if (ready) onConfirm(pass) }),
            trailingIcon = {
                IconButton(onClick = { show = !show }) {
                    Icon(if (show) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (show) "Hide passphrase" else "Show passphrase")
                }
            },
            isError = error != null,
            supportingText = when {
                error != null -> ({ Text(error) })
                pass.isNotEmpty() && !longEnough -> ({ Text("${BackupCrypto.MIN_PASSPHRASE - pass.length} more character${if (BackupCrypto.MIN_PASSPHRASE - pass.length == 1) "" else "s"}") })
                else -> null
            },
        )
        if (needsConfirm) {
            Spacer(Modifier.height(10.dp))
            VaultField(
                again, { again = it }, Modifier.fillMaxWidth(), label = { Text("Repeat passphrase") }, singleLine = true,
                visualTransformation = hidden,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (ready) onConfirm(pass) }),
                isError = again.isNotEmpty() && !matches,
                supportingText = if (again.isNotEmpty() && !matches) ({ Text("The two don't match yet") }) else null,
            )
        }
    }
}

@Composable
private fun SecurityScreen(strongBox: Boolean, onBack: () -> Unit) {
    val points = listOf(
        "No internet permission" to "The app cannot connect to the internet at all. Nothing is uploaded, synced or tracked.",
        "Hardware-backed key" to (if (strongBox) "Your vault key lives in this phone's StrongBox secure chip." else "Your vault key lives in this phone's Trusted Execution Environment (secure hardware)."),
        "Unlock every time" to "The hardware key works only after a fresh fingerprint or screen-lock check, every single time.",
        "AES-256-GCM encryption" to "All cards are stored in one encrypted file. The decryption key exists in memory only while the vault is open.",
        "Auto-lock" to "${if (isModern) "Settings" else "More"} → Auto-lock sets how long the vault stays open while you're away. Immediately also locks after 2 minutes without a touch and allows 2 minutes for selected app-launched activities. Turning off the screen locks the vault with every setting.",
        "No screenshots" to "Screenshots and screen recording are blocked, and the app shows blank in Recents.",
        "Clipboard hygiene" to "Copied numbers are marked sensitive (hidden from previews) and wiped after 45 seconds. Some keyboards, like Samsung Keyboard, still save them in their own clipboard history; Gboard doesn't.",
        "Hidden from screen readers" to "On Android 14+, apps with accessibility access can't read TorchKeep's screen. Real assistive tools like TalkBack still work.",
        "Pay needs an unlocked phone" to "The Pay notification's Copy buttons do nothing while the phone is locked, so other apps can't use them then.",
        "No cloud backup" to "Android backup and phone-to-phone transfer are switched off for this app.",
        "Your own backup" to "Export creates a file encrypted with your passphrase (PBKDF2-SHA256 600k rounds + AES-256-GCM). Keep it and the passphrase safe.",
    )
    VaultScaffold(
        topBar = {
            VaultTopBar(
                title = { Text("How your data is protected") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(points) { (title, body) ->
                Row {
                    Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.fillMaxWidth()) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Text(
                    "Important: if you remove your phone's screen lock, Android destroys the vault key and saved cards can't be opened again. Keep an encrypted backup.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

internal const val SUPPORT_EMAIL = "contact@captaintorch.in"

/** Opens the user's email app with a pre-filled bug report. Only app and device details, never vault data. */
internal fun openBugReport(ctx: android.content.Context, log: String? = null): Boolean {
    val info = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0) }.getOrNull()
    val version = "${info?.versionName ?: "?"} (build ${info?.longVersionCode ?: "?"})"
    val body = """
        |What happened:
        |
        |
        |What you expected:
        |
        |
        |Steps to reproduce:
        |1.
        |
        |(Please don't include card numbers, CVVs or PINs.)
        |
        |---
        |TorchKeep $version
        |Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}
        |Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})
    """.trimMargin() + (log?.let { "\n\n--- Debug log ---\n$it" } ?: "")
    val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:")).apply {
        putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(android.content.Intent.EXTRA_SUBJECT, "TorchKeep bug report · $version")
        putExtra(android.content.Intent.EXTRA_TEXT, body)
    }
    return runCatching { ctx.startActivity(intent) }.isSuccess
}
