package com.captaintorch.vault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Reminder settings of 2.0: one thing per block, every choice in view.

/** All reminder days at once, three to a row. Any number of them can be on. */
@Composable
internal fun DayGrid(days: Set<Int>, choices: List<Pair<Int, String>>, onToggle: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (day, label) ->
                    val on = day in days
                    val source = remember { MutableInteractionSource() }
                    Box(
                        Modifier.weight(1f).pressScale(source).heightIn(min = 48.dp).clip(MaterialTheme.shapes.medium)
                            .background(shade(if (on) cs.primary else LocalVaultExtras.current.fill))
                            .toggleable(on, source, indication = null, role = Role.Checkbox) { onToggle(day) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        Alignment.Center,
                    ) {
                        CompositionLocalProvider(
                            androidx.compose.material3.LocalContentColor provides shade(if (on) cs.onPrimary else cs.onSurface),
                            androidx.compose.material3.LocalTextStyle provides MaterialTheme.typography.labelLarge,
                        ) { ButtonLabel(label) }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun BlockTitle(text: String) =
    Text(text, Modifier.padding(top = 20.dp, bottom = 10.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)

@Composable
internal fun TimeRow(time: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(MaterialTheme.shapes.medium).background(LocalVaultExtras.current.fill)
            .clickable(onClickLabel = "Change time", role = Role.Button, onClick = onClick).heightIn(min = 52.dp).padding(start = 14.dp, end = 10.dp),
        Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Schedule, null, Modifier.size(20.dp), cs.onSurfaceVariant)
        Text("Time", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
        Text(time, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(20.dp), cs.onSurfaceVariant)
    }
}

/** Something in the phone's settings that can hold reminders back, with the way to it. */
@Composable
internal fun PhoneFix(icon: ImageVector, title: String, body: String, action: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(MaterialTheme.shapes.medium).background(LocalVaultExtras.current.fill)
            .clickable(onClickLabel = action, role = Role.Button, onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(20.dp), cs.onSurface)
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
            Text(action, style = MaterialTheme.typography.labelLarge, color = cs.onSurface, textAlign = TextAlign.End)
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(20.dp), cs.onSurfaceVariant)
        }
        Text(body, Modifier.padding(start = 30.dp), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
    }
}

@Composable
internal fun PrivacyNote(text: String) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.padding(top = 18.dp), Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Rounded.Lock, null, Modifier.padding(top = 2.dp).size(16.dp), cs.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
    }
}
