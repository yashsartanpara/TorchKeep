package com.captaintorch.vault.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.data.CardType

/** A filter chosen in the options sheet. Shown on the wallet itself, so hidden cards never look lost. */
internal class AppliedFilter(val label: String, val clear: () -> Unit)

@Composable
internal fun WalletControls(
    count: Int, total: Int, query: String, onQuery: (String) -> Unit, searching: Boolean, onSearch: (Boolean) -> Unit,
    type: CardType?, onType: (CardType?) -> Unit, applied: List<AppliedFilter>, onOptions: () -> Unit,
) {
    WalletHeader("My cards", "Bank, card, holder or last 4", count, query, onQuery, searching, onSearch, applied.isNotEmpty(), onOptions,
        total, applied) {
        ChoicePill(type == null, "All") { onType(null) }
        CardType.entries.forEach { item -> ChoicePill(type == item, item.label) { onType(item) } }
    }
}

@Composable
internal fun WalletHeader(
    title: String, placeholder: String, count: Int, query: String, onQuery: (String) -> Unit,
    searching: Boolean, onSearch: (Boolean) -> Unit, filtered: Boolean, onOptions: () -> Unit,
    total: Int = count, applied: List<AppliedFilter> = emptyList(),
    filters: @Composable RowScope.() -> Unit,
) {
    val focus = remember { FocusRequester() }
    val cs = MaterialTheme.colorScheme
    @Composable
    fun OptionsButton() {
        IconButton(onOptions, Modifier.then(if (filtered) Modifier.background(cs.primary, CircleShape) else Modifier)) {
            Icon(Icons.Rounded.Tune, "Layout, sort and filters", tint = if (filtered) cs.onPrimary else cs.onSurface)
        }
    }
    Column(Modifier.fillMaxWidth().animateContentSize(Motion.panel()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedContent(searching, label = "Wallet search") { expanded ->
            if (expanded) {
                VaultField(query, { onQuery(it.take(40)) }, Modifier.fillMaxWidth().focusRequester(focus),
                    singleLine = true, placeholder = { Text(placeholder, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = { IconButton({ onSearch(false) }) { Icon(Icons.Rounded.Close, "Close search") } })
                LaunchedEffect(Unit) { focus.requestFocus() }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(10.dp))
                    Text(if (count < total) "$count of $total" else count.toString(), Modifier.background(LocalVaultExtras.current.fill, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Row(Modifier.glass()) {
                        IconButton({ onSearch(true) }) { Icon(Icons.Rounded.Search, "Search cards") }
                        OptionsButton()
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                filters()
            }
            if (searching) Box(Modifier.glass()) { OptionsButton() }
        }
        if (applied.isNotEmpty()) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                if (applied.size == 1) Text("Showing only", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                applied.forEach { AppliedPill(it) }
            }
            if (applied.size > 1) TextButton({ applied.forEach { it.clear() } }) { Text("Clear all", maxLines = 1) }
        }
    }
}

/** The whole pill clears its filter, not just the small cross. */
@Composable
private fun AppliedPill(filter: AppliedFilter) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.pressable { filter.clear() }.heightIn(min = 38.dp).clip(CircleShape).background(cs.primary)
            .semantics { contentDescription = "Clear filter: ${filter.label}" }
            .padding(start = 14.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(filter.label, Modifier.widthIn(max = 180.dp), color = cs.onPrimary, style = MaterialTheme.typography.labelLarge,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(Icons.Rounded.Close, null, Modifier.size(16.dp), tint = cs.onPrimary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WalletOptions(
    view: CardView, views: List<Segment<CardView>>, sort: CardSort, banks: List<Pair<String, Int>>, bank: String?,
    holders: List<String>, holder: String?, dismiss: () -> Unit,
    apply: (CardView, CardSort, String?, String?) -> Unit,
) {
    var layout by remember { mutableStateOf(view) }
    var order by remember { mutableStateOf(sort) }
    var issuer by remember { mutableStateOf(bank) }
    var owner by remember { mutableStateOf(holder) }
    EntrySheet("Customise wallet", dismiss) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LayoutPicker(layout, views) { layout = it }
            Text("Sort by", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                CardSort.entries.forEach { option -> ChoicePill(order == option, option.short) { order = option } }
            }
            if (holders.any { it.isNotBlank() }) {
                Text("Cardholder", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    ChoicePill(owner == null, "All holders") { owner = null }
                    holders.forEach { h -> ChoicePill(h == owner, h.ifBlank { "No name" }) { owner = h } }
                }
            }
            if (banks.size > 1) {
                Text("Bank", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    ChoicePill(issuer == null, "All banks") { issuer = null }
                    banks.forEach { (name, n) -> ChoicePill(issuer == name, "$name · $n") { issuer = name } }
                }
            }
            Text("Swipe left for quick actions, right to manage. Hold and drag to reorder.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton({ apply(layout, order, issuer, owner) }, Modifier.fillMaxWidth()) { Text("Apply") }
    }
}

@Composable
internal fun LayoutPicker(layout: CardView, views: List<Segment<CardView>>, select: (CardView) -> Unit) {
    Text("Layout", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        views.forEach { item ->
            val picked = item.value == layout
            val shape = RoundedCornerShape(18.dp)
            Column(Modifier.weight(1f).pressable { select(item.value) }.glass(shape)
                .border(if (picked) 2.dp else 0.dp, if (picked) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent, shape)
                .padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(requireNotNull(item.icon), null)
                Spacer(Modifier.height(7.dp))
                Text(when (item.value) {
                    CardView.CARDS -> "Full cards"
                    CardView.STACK -> "Stacked"
                    CardView.COMPACT -> "Compact"
                }, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
