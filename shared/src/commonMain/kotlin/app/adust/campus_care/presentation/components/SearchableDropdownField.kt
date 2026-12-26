package app.adust.campus_care.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.adust.campus_care.presentation.theme.CampusColors

data class DropdownOptionItem(
    val value: String,
    val label: String,
    val subtitle: String? = null,
)

@Composable
fun SearchableDropdownField(
    label: String,
    placeholder: String,
    value: String,
    options: List<DropdownOptionItem>,
    onSelect: (DropdownOptionItem) -> Unit,
    emptyText: String = "No options found.",
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    val selected = options.firstOrNull { it.value == value || it.label == value }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = { open = true },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selected?.label ?: value.ifBlank { placeholder },
                    color = if (selected == null && value.isBlank()) CampusColors.TextMuted else CampusColors.TextPrimary,
                )
                Text("▼", color = CampusColors.TextMuted)
            }
        }
    }

    if (open) {
        val filtered = remember(search, options) {
            val q = search.trim().lowercase()
            if (q.isEmpty()) {
                options
            } else {
                options.filter {
                    it.label.lowercase().contains(q) || (it.subtitle?.lowercase()?.contains(q) == true)
                }
            }
        }

        Dialog(
            onDismissRequest = {
                open = false
                search = ""
            },
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()

                    if (filtered.isEmpty()) {
                        Text(
                            text = emptyText,
                            color = CampusColors.TextMuted,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                            items(filtered, key = { "${it.value}-${it.label}" }) { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelect(item)
                                            open = false
                                            search = ""
                                        }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (item.value == value) FontWeight.Bold else FontWeight.Medium,
                                        color = if (item.value == value) CampusColors.Primary else CampusColors.TextPrimary,
                                    )
                                    if (!item.subtitle.isNullOrBlank()) {
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CampusColors.TextMuted,
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MultiSearchableDropdownField(
    label: String,
    placeholder: String,
    values: List<String>,
    options: List<DropdownOptionItem>,
    onChange: (List<String>) -> Unit,
    emptyText: String = "No options found.",
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = { open = true },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (values.isNotEmpty()) values.joinToString(", ") else placeholder,
                    color = if (values.isEmpty()) CampusColors.TextMuted else CampusColors.TextPrimary,
                )
                Text("▼", color = CampusColors.TextMuted)
            }
        }
    }

    if (open) {
        val filtered = remember(search, options) {
            val q = search.trim().lowercase()
            if (q.isEmpty()) {
                options
            } else {
                options.filter {
                    it.label.lowercase().contains(q) || (it.subtitle?.lowercase()?.contains(q) == true)
                }
            }
        }

        Dialog(
            onDismissRequest = {
                open = false
                search = ""
            },
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()

                    if (filtered.isEmpty()) {
                        Text(
                            text = emptyText,
                            color = CampusColors.TextMuted,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                            items(filtered, key = { "${it.value}-${it.label}" }) { item ->
                                val checked = item.value in values
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val next = if (checked) values - item.value else values + item.value
                                            onChange(next)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            val next = if (checked) values - item.value else values + item.value
                                            onChange(next)
                                        },
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                                            color = if (checked) CampusColors.Primary else CampusColors.TextPrimary,
                                        )
                                        if (!item.subtitle.isNullOrBlank()) {
                                            Text(
                                                text = item.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CampusColors.TextMuted,
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            open = false
                            search = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (values.isEmpty()) "Done" else "Done (${values.size} selected)")
                    }
                }
            }
        }
    }
}
