package com.karelisio.kalisto.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.res.painterResource
import com.karelisio.kalisto.R

/** Position dans un groupe : coins larges aux extrémités, serrés au milieu (listes segmentées M3E). */
enum class GroupPosition { Single, First, Middle, Last }

fun groupPosition(index: Int, count: Int): GroupPosition = when {
    count <= 1 -> GroupPosition.Single
    index == 0 -> GroupPosition.First
    index == count - 1 -> GroupPosition.Last
    else -> GroupPosition.Middle
}

private fun GroupPosition.shape(): Shape {
    val big = 24.dp
    val small = 6.dp
    return when (this) {
        GroupPosition.Single -> RoundedCornerShape(big)
        GroupPosition.First -> RoundedCornerShape(topStart = big, topEnd = big, bottomStart = small, bottomEnd = small)
        GroupPosition.Middle -> RoundedCornerShape(small)
        GroupPosition.Last -> RoundedCornerShape(topStart = small, topEnd = small, bottomStart = big, bottomEnd = big)
    }
}

/** Groupe de lignes séparées de 2 dp. */
@Composable
fun SettingsGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp), content = content)
}

/** Ligne de réglage : emoji en forme tonale, titre, description, contenu de fin. */
@Composable
fun SettingsRow(
    emoji: String,
    title: String,
    position: GroupPosition,
    modifier: Modifier = Modifier,
    description: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    /** Contenu sous la ligne (ex. boutons segmentés du thème). */
    bottom: @Composable (() -> Unit)? = null,
) {
    val shape = position.shape()
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        // Découpe avant le modificateur cliquable : l'ondulation suit les coins arrondis.
        modifier = Modifier.fillMaxWidth().clip(shape).then(modifier),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(emoji = emoji, seed = title, size = 44.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    description?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                trailing?.let {
                    Spacer(Modifier.width(12.dp))
                    it()
                }
            }
            bottom?.let {
                Spacer(Modifier.height(12.dp))
                it()
            }
        }
    }
}

/** Ligne avec interrupteur : toute la ligne est cliquable (rôle Switch). */
@Composable
fun SwitchRow(
    emoji: String,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    position: GroupPosition,
    description: String? = null,
) {
    SettingsRow(
        emoji = emoji,
        title = title,
        description = description,
        position = position,
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(SwitchDefaults.IconSize)) }
                } else {
                    null
                },
            )
        },
    )
}
