package com.captaintorch.vault.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.captaintorch.vault.BuildConfig
import kotlinx.coroutines.launch

/** Home owns the backup and auto-lock dialogs; the Settings page only opens them. */
internal class HomeCommands {
    var autoLock: () -> Unit = {}
    var export: () -> Unit = {}
    var import: () -> Unit = {}
}

@Composable
internal fun SettingsScreen(
    commands: HomeCommands, autoLock: String, issues: Int, onBack: () -> Unit,
    onAppearance: () -> Unit, onSecurity: () -> Unit, onPrivacyCheck: () -> Unit,
    onReport: () -> Unit, onDebugLogs: () -> Unit, onSupport: () -> Unit, onClassic: () -> Unit, onTour: () -> Unit,
) {
    val look = LocalAppearance.current
    val ripple = LocalThemeRipple.current
    val scope = rememberCoroutineScope()
    VaultScaffold(topBar = {
        VaultTopBar(title = { Text("Settings") },
            navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp)) {
            Group("Appearance") {
                Segmented(listOf(ThemeChoice.SYSTEM, ThemeChoice.LIGHT, ThemeChoice.DARK).map { Segment(it, it.label) }, look.glassTheme,
                    { mode -> if (mode != look.glassTheme) scope.launch { ripple.change { look.setGlassMode(mode) } } },
                    Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp), height = 46.dp)
                Item(Icons.Rounded.FormatSize, "Theme and text size", look.glassSize.label, onAppearance)
                RowDivider()
                Item(Icons.Rounded.History, "Use Classic layout", "The original TorchKeep", onClassic)
            }
            Group("Security") {
                Item(Icons.Rounded.LockClock, "Auto-lock", autoLock) { commands.autoLock() }
                RowDivider()
                Item(Icons.Rounded.VerifiedUser, "Phone security check",
                    if (issues == 0) "No open warnings" else "$issues to review", onPrivacyCheck)
                RowDivider()
                Item(Icons.Rounded.Shield, "How your data is protected", null, onSecurity)
            }
            Group("Backup") {
                Item(Icons.Rounded.Backup, "Export encrypted backup", "Protected by a passphrase you choose") { commands.export() }
                RowDivider()
                Item(Icons.Rounded.Restore, "Import backup", "Cards you already have are skipped") { commands.import() }
            }
            Group("Help") {
                Item(Icons.Rounded.Swipe, "Quick tour", "Swipe, sort, arrange and accounts", onTour)
                RowDivider()
                Item(Icons.Rounded.BugReport, "Report a bug", null, onReport)
                RowDivider()
                Item(Icons.Rounded.Description, "Debug logs", null, onDebugLogs)
                RowDivider()
                Item(Icons.Rounded.Favorite, "Support TorchKeep", null, onSupport)
            }
            Text("TorchKeep ${BuildConfig.VERSION_NAME}", Modifier.fillMaxWidth().padding(top = 24.dp), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, Modifier.padding(start = 6.dp, top = 18.dp, bottom = 9.dp).semantics { heading() },
        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Panel(Modifier.fillMaxWidth(), content = content)
}

@Composable
private fun Item(icon: ImageVector, title: String, detail: String?, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = click).heightIn(min = 62.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, null, Modifier.size(23.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
