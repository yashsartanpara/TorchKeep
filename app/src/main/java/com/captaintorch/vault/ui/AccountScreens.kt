package com.captaintorch.vault.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.activity.compose.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.captaintorch.vault.data.CardDesigns
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.BankAccount
import com.captaintorch.vault.data.Ifsc
import com.captaintorch.vault.parse.AccountTextParser
import com.captaintorch.vault.parse.ParsedAccount

/** Search by bank, holder, IFSC, or digits of the account number (the last 4 or more). */
internal fun BankAccount.matches(query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    if (q.all { it.isDigit() }) return number.contains(q)
    return listOf(bank, holder, ifsc).any { it.contains(q, ignoreCase = true) }
}

/** What a payer needs, one field per line, in the order banking apps ask for it. */
internal fun BankAccount.shareText(): String = listOfNotNull(
    "Account holder: $holder".takeIf { holder.isNotBlank() },
    "Account number: $number",
    "IFSC: $ifsc",
    "Bank: $bank".takeIf { bank.isNotEmpty() },
    "MMID: $mmid".takeIf { mmid.isNotEmpty() },
).joinToString("\n")

/** The bank's logo on a white tile, or its initials when TorchKeep has no logo for it. */
@Composable
internal fun AccountMark(account: BankAccount, size: Dp = 40.dp) {
    val logo = remember(account.ifsc) { Ifsc.brand(account.ifsc)?.logo }
    if (logo == null) {
        BrandTile(account.title, size)
        return
    }
    Box(Modifier.size(size).clip(RoundedCornerShape(size * 0.28f)).background(Color.White), Alignment.Center) {
        Image(painterResource(logo), null, Modifier.padding(size * 0.16f).fillMaxSize())
    }
}

@Composable
fun AccountListContent(
    accounts: List<BankAccount>,
    pad: PaddingValues,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onEdit: (String) -> Unit = {},
    onDelete: (String) -> Unit = {},
    onTogglePin: (BankAccount) -> Unit = {},
    onExternalLaunch: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val listState = rememberLazyListState()
    val underDock = isModern && accounts.isNotEmpty()
    Box(Modifier.fillMaxSize().padding(if (underDock) pad.withoutBottom() else pad)) {
        if (accounts.isEmpty()) {
            EmptyAccounts(onAdd)
            return@Box
        }
        var query by remember { mutableStateOf("") }
        var tray by remember { mutableStateOf<OpenTray?>(null) }
        var deleting by remember { mutableStateOf<BankAccount?>(null) }
        LaunchedEffect(listState.isScrollInProgress) { if (listState.isScrollInProgress) tray = null }
        BackHandler(tray != null) { tray = null }
        fun shareAccount(a: BankAccount) {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, a.shareText())
            onExternalLaunch()
            runCatching { ctx.startActivity(Intent.createChooser(send, "Share account details")) }
                .onFailure { Toast.makeText(ctx, "No app available to share text", Toast.LENGTH_SHORT).show() }
        }
        deleting?.let { a ->
            VaultDialog(true, { deleting = null }, "Delete this account?",
                buttons = {
                    TextButton({ deleting = null }) { Text("Cancel") }
                    PrimaryButton({ deleting = null; onDelete(a.id) }, danger = true) { Text("Delete") }
                },
            ) { Text("${a.title} ending ${a.last4} will be removed from this phone.") }
        }
        val sorted = remember(accounts) { accounts.sortedWith(compareByDescending<BankAccount> { it.pinned }.thenBy { it.addedAt }) }
        val shown = remember(sorted, query) { sorted.filter { it.matches(query) } }
        val modern = isModern
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = if (underDock) pad.calculateBottomPadding() + 24.dp else 96.dp),
            verticalArrangement = Arrangement.spacedBy(if (isModern) 12.dp else 8.dp),
        ) {
            if (accounts.size > 1) item(key = "search") {
                VaultField(
                    query, { query = it.take(40) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Bank, name, IFSC or last 4", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Clear search") } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
            }
            if (shown.isEmpty()) item(key = "no-match") {
                Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No matching accounts", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { query = "" }) { Text("Clear search") }
                }
            }
            if (modern) items(shown, key = { it.id }) { a ->
                Box(Modifier.fillMaxWidth().animateItem()) {
                    SwipeFrame(a.id, a.last4, compact = false, collapsed = false, dragging = false, hint = false,
                        open = tray?.takeIf { it.id == a.id }?.tray,
                        onTray = { side -> tray = side?.let { OpenTray(a.id, it) } }, onHint = {},
                        actions = { modifier, progress, allow, manage ->
                            AccountActions(modifier, a, progress, allow, manage,
                                share = { tray = null; shareAccount(a) },
                                pin = { tray = null; onTogglePin(a) },
                                edit = { tray = null; onEdit(a.id) },
                                delete = { tray = null; deleting = a })
                        }) {
                        AccountFace(a, Modifier.pressable { if (tray != null) tray = null else onOpen(a.id) })
                    }
                }
            }
            else items(shown, key = { it.id }) { a ->
                Panel(Modifier.fillMaxWidth().animateItem(), onClick = { onOpen(a.id) }) {
                    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AccountMark(a)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (a.holder.isNotBlank()) Text(a.holder, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("•••• ${a.last4}  ·  ${a.ifsc}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Spacer(Modifier.width(8.dp))
                        CopyButton("A/c no.") { SecureClipboard.copy(ctx, a.number, "Account number") }
                    }
                }
            }
        }
        if (!isModern) ExtendedFloatingActionButton(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            onClick = onAdd,
            icon = { Icon(Icons.Rounded.Add, "Add bank account") },
            text = { Text("Add account") },
            expanded = rememberFabExpanded(listState),
            shape = RoundedCornerShape(18.dp),
            elevation = FloatingActionButtonDefaults.elevation(3.dp, 1.dp, 3.dp, 3.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

/** Glass look: the account as a card, in its bank's colours, like the bank cards on the first tab. */
@Composable
internal fun AccountFace(account: BankAccount, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val brand = remember(account.ifsc) { Ifsc.brand(account.ifsc) }
    val design = remember(account.ifsc) { CardDesigns.forCard(brand?.name ?: account.bank, "") }
    val face = if (design != null) Brush.linearGradient(listOf(Color(design.c1), Color(design.c2)))
        else Brush.linearGradient(listOf(Color(0xFF1E2A3A), Color(0xFF3A4A60)))
    val fg = if (design?.isLight == true) Color(0xFF1C1D21) else Color.White
    Box(modifier.fillMaxWidth().heightIn(min = 172.dp).shadow(2.dp, shape).clip(shape).background(face)) {
        Box(Modifier.matchParentSize().stillArt().foil())
        CapTextScale(1.1f) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AccountMark(account, 34.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(account.title, color = fg, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (account.pinned) Icon(Icons.Rounded.PushPin, "Pinned", Modifier.size(16.dp), fg.copy(.8f))
                }
                Spacer(Modifier.height(18.dp))
                Text("ACCOUNT NUMBER", color = fg.copy(.7f), fontSize = 9.sp, lineHeight = 11.sp, letterSpacing = 1.sp)
                Text("••••  ${account.last4}", color = fg, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    fontSize = 19.sp, letterSpacing = 1.4.sp, maxLines = 1)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(account.holder.uppercase().ifBlank { " " }, color = fg.copy(.92f), style = MaterialTheme.typography.bodyMedium,
                        letterSpacing = 1.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    if (account.mmid.isNotEmpty()) {
                        FaceField("MMID", account.mmid, fg)
                        Spacer(Modifier.width(14.dp))
                    }
                    FaceField("IFSC", account.ifsc, fg)
                }
            }
        }
    }
}

@Composable
private fun FaceField(label: String, value: String, fg: Color) {
    Column(horizontalAlignment = Alignment.End) {
        Text(label, color = fg.copy(.7f), fontSize = 9.sp, lineHeight = 11.sp, letterSpacing = 1.sp)
        Text(value, color = fg, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), maxLines = 1)
    }
}

@Composable
internal fun AccountActions(
    modifier: Modifier, account: BankAccount, progress: () -> Float, interactive: Boolean, manage: Boolean,
    share: () -> Unit, pin: () -> Unit, edit: () -> Unit, delete: () -> Unit,
) {
    val ctx = LocalContext.current
    val extra = account.customerId.isNotEmpty()
    TrayActions(modifier, if (manage) 3 else if (extra) 6 else 5, progress, interactive) { action ->
        if (manage) {
            action(0, if (account.pinned) "Unpin" else "Pin", Icons.Rounded.PushPin, click = pin)
            action(1, "Edit", Icons.Rounded.Edit, click = edit)
            action(2, "Delete", Icons.Rounded.DeleteOutline, click = delete)
        } else {
            action(0, "A/c no.", Icons.Rounded.ContentCopy, copy = true) { SecureClipboard.copy(ctx, account.number, "Account number") }
            action(1, "IFSC", Icons.Rounded.Tag, copy = true) { SecureClipboard.copy(ctx, account.ifsc, "IFSC") }
            action(2, "Name", Icons.Rounded.Person, account.holder.isNotBlank(), copy = true) { SecureClipboard.copy(ctx, account.holder, "Account holder") }
            action(3, "All", Icons.Rounded.ContentPasteGo, copy = true) { SecureClipboard.copy(ctx, account.shareText(), "Account details") }
            action(4, "Share", Icons.Rounded.Share, click = share)
            if (extra) action(5, "Cust. ID", Icons.Rounded.Badge, copy = true) { SecureClipboard.copy(ctx, account.customerId, "Customer ID") }
        }
    }
}

@Composable
private fun EmptyAccounts(onAdd: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(96.dp).then(if (isModern) Modifier.glass(RoundedCornerShape(30.dp)) else
            Modifier.clip(RoundedCornerShape(30.dp)).background(cs.secondaryContainer)), Alignment.Center) {
            Icon(Icons.Rounded.AccountBalance, null, Modifier.size(44.dp), tint = if (isModern) cs.onSurface else cs.onSecondaryContainer)
        }
        Spacer(Modifier.height(24.dp))
        Text("Add a bank account", style = type.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(
            "Keep account numbers and IFSC codes ready to copy or share when someone pays you. Everything stays on this phone.",
            Modifier.widthIn(max = 300.dp), color = cs.onSurfaceVariant, style = type.bodyLarge, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(26.dp))
        PrimaryButton(onAdd, Modifier.widthIn(min = 196.dp).heightIn(min = 52.dp)) {
            Icon(Icons.Rounded.Add, null, Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add bank account")
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun AccountDetailScreen(
    account: BankAccount,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExternalLaunch: () -> Unit,
) {
    val ctx = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    VaultDialog(confirmDelete, { confirmDelete = false }, "Delete this account?",
        buttons = {
            TextButton({ confirmDelete = false }) { Text("Cancel") }
            PrimaryButton({ confirmDelete = false; onDelete() }, danger = true) { Text("Delete") }
        },
    ) { Text("${account.title} ending ${account.last4} will be removed from this phone.") }

    VaultScaffold(
        topBar = {
            VaultTopBar(
                title = { Text(account.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Edit account") }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Rounded.Delete, "Delete account") }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccountMark(account, 52.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(account.title, style = MaterialTheme.typography.titleLarge)
                    Text("Account ending ${account.last4}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Panel(Modifier.fillMaxWidth()) {
                if (account.holder.isNotBlank()) {
                    FieldRow("Account holder", account.holder) {
                        CopyIcon("Copy name") { SecureClipboard.copy(ctx, account.holder, "Name") }
                    }
                    RowDivider()
                }
                FieldRow("Account number", account.number, digits = true) {
                    CopyIcon("Copy account number") { SecureClipboard.copy(ctx, account.number, "Account number") }
                }
                RowDivider()
                FieldRow("IFSC", account.ifsc, digits = true) {
                    CopyIcon("Copy IFSC") { SecureClipboard.copy(ctx, account.ifsc, "IFSC") }
                }
                if (account.mmid.isNotEmpty()) {
                    RowDivider()
                    FieldRow("MMID", account.mmid, digits = true) {
                        CopyIcon("Copy MMID") { SecureClipboard.copy(ctx, account.mmid, "MMID") }
                    }
                }
                if (account.customerId.isNotEmpty()) {
                    RowDivider()
                    FieldRow("Customer ID", account.customerId, digits = true) {
                        CopyIcon("Copy customer ID") { SecureClipboard.copy(ctx, account.customerId, "Customer ID") }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton(onClick = { SecureClipboard.copy(ctx, account.shareText(), "Account details") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Copy all")
                }
                PrimaryButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, account.shareText())
                    onExternalLaunch()
                    runCatching { ctx.startActivity(Intent.createChooser(send, "Share account details")) }
                        .onFailure { Toast.makeText(ctx, "No app available to share text", Toast.LENGTH_SHORT).show() }
                }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Share, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Share")
                }
            }
            Text("Share sends the name, account number, IFSC, bank and MMID as text. The customer ID stays private.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AccountEditScreen(
    existing: BankAccount?,
    /** [BankAccount.key] of the other saved accounts: typing one of these blocks Save. */
    otherKeys: Set<String>,
    savedHolders: List<String>,
    onBack: () -> Unit,
    onSave: (BankAccount) -> Unit,
    /** Read from a message shared into TorchKeep. */
    initial: ParsedAccount? = null,
) {
    val ctx = LocalContext.current
    var holder by remember { mutableStateOf(existing?.holder ?: initial?.holder.orEmpty()) }
    var number by remember { mutableStateOf(existing?.number ?: initial?.number.orEmpty()) }
    // Typed twice, as banks ask: a wrong digit sends someone's money to a stranger. Pasted or shared details
    // fill both, since they were not typed.
    var again by remember { mutableStateOf(existing?.number ?: initial?.number.orEmpty()) }
    var ifsc by remember { mutableStateOf(existing?.ifsc ?: initial?.ifsc.orEmpty()) }
    var mmid by remember { mutableStateOf(existing?.mmid ?: initial?.mmid.orEmpty()) }
    var customerId by remember { mutableStateOf(existing?.customerId ?: initial?.customerId.orEmpty()) }
    var pasteMsg by remember { mutableStateOf(if (initial != null) "Filled in from the shared message. Check the details before saving." else null) }

    fun paste() {
        val cm = ctx.getSystemService(android.content.ClipboardManager::class.java)
        val text = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()
        val p = AccountTextParser.parse(text)
        if (p == null) {
            pasteMsg = if (text.isBlank()) "Nothing to paste. Copy a message with the account number and IFSC first."
                else "No account number and IFSC found in the copied text."
            return
        }
        if (p.holder.isNotEmpty()) holder = p.holder
        number = p.number; again = p.number; ifsc = p.ifsc
        if (p.mmid.isNotEmpty()) mmid = p.mmid
        if (p.customerId.isNotEmpty()) customerId = p.customerId
        pasteMsg = "Filled in from the copied message. Check the details before saving."
    }

    val draft = BankAccount(holder = holder, number = number, ifsc = ifsc)
    val duplicate = Ifsc.isAccountNumber(number) && Ifsc.isValid(ifsc) && draft.key in otherKeys
    val numberOk = Ifsc.isAccountNumber(number)
    val mismatch = again.isNotEmpty() && again != number
    val ifscOk = Ifsc.isValid(ifsc)
    val mmidOk = mmid.isEmpty() || Ifsc.isMmid(mmid)
    val bank = Ifsc.bank(ifsc)

    VaultScaffold(
        topBar = {
            VaultTopBar(
                title = { Text(if (existing == null) "Add bank account" else "Edit bank account") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
            )
        },
        bottomBar = {
            SaveBar(
                onClick = {
                    onSave((existing ?: BankAccount(holder = "", number = "", ifsc = "")).copy(
                        holder = holder.trim(), number = number, ifsc = ifsc, mmid = mmid, customerId = customerId,
                    ))
                },
                enabled = holder.isNotBlank() && numberOk && again == number && ifscOk && mmidOk && !duplicate,
                label = "Save account",
            )
        },
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad).verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SoftButton(onClick = ::paste, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.ContentPaste, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Paste account details")
            }
            pasteMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            SuggestField(
                holder, { holder = it }, "Account holder name",
                savedHolders.filter { holder.isBlank() || it.contains(holder.trim(), ignoreCase = true) }.map { Suggestion(it) },
                { holder = it.label }, Modifier.fillMaxWidth(),
            )
            VaultField(
                number, { number = it.filter(Char::isDigit).take(18) }, label = { Text("Account number") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                isError = duplicate || (number.length >= 6 && !numberOk),
                supportingText = if (duplicate) { { Text("This account is already saved") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )
            VaultField(
                again, { again = it.filter(Char::isDigit).take(18) }, label = { Text("Re-enter account number") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), isError = mismatch,
                supportingText = if (mismatch) { { Text("The account numbers don't match") } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )
            VaultField(
                ifsc, { ifsc = Ifsc.clean(it).take(11) }, label = { Text("IFSC") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                isError = ifsc.length == 11 && !ifscOk,
                supportingText = {
                    Text(when {
                        ifsc.length == 11 && !ifscOk -> "An IFSC is 4 letters, a 0, then 6 letters or digits"
                        bank != null -> bank
                        ifsc.isEmpty() -> "11 characters, on your cheque book or passbook"
                        else -> " "
                    })
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, capitalization = KeyboardCapitalization.Characters),
            )
            VaultField(
                mmid, { mmid = it.filter(Char::isDigit).take(7) }, label = { Text("MMID (optional)") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), isError = mmid.isNotEmpty() && !mmidOk,
                supportingText = { Text("7 digits, for IMPS with your mobile number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )
            VaultField(
                customerId, { customerId = Ifsc.cleanCustomerId(it) }, label = { Text("Customer ID (optional)") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("For net banking. Never included when you share") },
                // Password type: the keyboard shows no suggestions and doesn't learn it. The text stays visible.
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
            )
        }
    }
}
