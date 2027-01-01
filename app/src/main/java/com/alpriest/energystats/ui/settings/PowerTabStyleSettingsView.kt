package com.alpriest.energystats.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alpriest.energystats.preview.FakeConfigManager
import com.alpriest.energystats.shared.config.ConfigManaging
import com.alpriest.energystats.shared.models.ColorThemeMode
import com.alpriest.energystats.shared.models.PowerTabStyle
import com.alpriest.energystats.ui.helpers.SegmentedControl
import com.alpriest.energystats.ui.theme.EnergyStatsTheme

private val defaultPowerTabItems = listOf(
    "Current solar",
    "Current grid",
    "Current CT2",
    "Current home",
    "Current battery",
    "Current battery time estimate",
    "Current battery SoC",
    "Total solar",
    "Total grid in",
    "Total grid out",
    "Total home"
)

@Composable
fun PowerTabStyleSettingsView(configManager: ConfigManaging) {
    var style by remember { mutableStateOf(configManager.powerTabStyle) }
    var orderedItems by remember { mutableStateOf(defaultPowerTabItems) }
    var selectedItems by remember { mutableStateOf(defaultPowerTabItems.toSet()) }
    var fontSize by remember { mutableIntStateOf(28) }
    val context = LocalContext.current

    fun moveItem(from: Int, to: Int) {
        if (to in orderedItems.indices) {
            orderedItems = orderedItems.toMutableList().apply {
                add(to, removeAt(from))
            }
        }
    }

    SettingsPage {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsPadding.PANEL_OUTER_HORIZONTAL, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                SegmentedControl(
                    items = PowerTabStyle.entries.map { it.title(context) },
                    defaultSelectedItemIndex = style.ordinal,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    style = PowerTabStyle.entries[it]
                }
            }

            Text(style.description(context), style = MaterialTheme.typography.bodyLarge)

            if (style != PowerTabStyle.Flow) {
                SettingsColumn {
                    orderedItems.forEachIndexed { index, item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .toggleable(
                                        value = item in selectedItems,
                                        role = Role.Checkbox,
                                        onValueChange = { checked ->
                                            selectedItems = if (checked) selectedItems + item else selectedItems - item
                                        }
                                    )
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                                Checkbox(checked = item in selectedItems, onCheckedChange = null)
                            }

                            IconButton(onClick = { moveItem(index, index - 1) }, enabled = index > 0) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Move $item up")
                            }
                            IconButton(onClick = { moveItem(index, index + 1) }, enabled = index < orderedItems.lastIndex) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Move $item down")
                            }
                        }
                        if (index < orderedItems.lastIndex) HorizontalDivider()
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(18, 28, 38).forEach { size ->
                        val selected = fontSize == size
                        OutlinedButton(
                            onClick = { fontSize = size },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("abc", fontSize = size.sp, lineHeight = 44.sp)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Flow")
@Composable
private fun PowerTabStyleFlowPreview() {
    EnergyStatsTheme(colorThemeMode = ColorThemeMode.Light) {
        PowerTabStyleSettingsView(configManager = FakeConfigManager().apply { powerTabStyle = PowerTabStyle.Flow })
    }
}

@Preview(showBackground = true, name = "List", heightDp = 900)
@Composable
private fun PowerTabStyleSettingsViewPreview() {
    EnergyStatsTheme(colorThemeMode = ColorThemeMode.Light) {
        PowerTabStyleSettingsView(configManager = FakeConfigManager().apply { powerTabStyle = PowerTabStyle.List })
    }
}
