package com.repairmemory.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.cleanName
import com.repairmemory.app.data.Item

@Composable
fun PartsList(model: RepairViewModel, repairId: Long) {
    val items by remember(repairId) { model.items(repairId) }.collectAsState(initial = emptyList())
    var text by rememberSaveable { mutableStateOf("") }
    var tool by rememberSaveable { mutableStateOf(false) }
    val parts = items.filterNot { it.tool }
    val tools = items.filter { it.tool }
    LazyColumn(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Parts & tools", style = MaterialTheme.typography.headlineSmall)
                Text("Keep track of what you remove and what you'll need to put it back.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Add to your checklist", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth(), label = { Text("Part or tool name") }, leadingIcon = { Icon(if (tool) Icons.Default.Handyman else Icons.Default.Memory, null) }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(!tool, { tool = false }, label = { Text("Part") }, leadingIcon = { Icon(Icons.Default.Memory, null, Modifier.size(16.dp)) })
                        FilterChip(tool, { tool = true }, label = { Text("Tool") }, leadingIcon = { Icon(Icons.Default.Handyman, null, Modifier.size(16.dp)) })
                        Spacer(Modifier.weight(1f))
                        Button({ cleanName(text)?.let { model.addItem(Item(repairId = repairId, name = it, tool = tool)) }; text = "" }, enabled = cleanName(text) != null) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text("Add")
                        }
                    }
                }
            }
        }
        item { ChecklistHeader("Parts", parts.count { it.checked }, parts.size, Icons.Default.Memory) }
        if (parts.isEmpty()) item { EmptyChecklist("No parts recorded yet", "Add removed components here to keep them accounted for.") }
        items(parts, key = { it.id }) { item -> ChecklistItem(item.name, item.checked, { model.update(item.copy(checked = it)) }, { model.delete(item) }) }
        item { ChecklistHeader("Tools", tools.count { it.checked }, tools.size, Icons.Default.Handyman) }
        if (tools.isEmpty()) item { EmptyChecklist("No tools added yet", "List the tools needed for this repair.") }
        items(tools, key = { it.id }) { item -> ChecklistItem(item.name, item.checked, { model.update(item.copy(checked = it)) }, { model.delete(item) }) }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun ChecklistHeader(title: String, checked: Int, total: Int, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Text(title, Modifier.weight(1f).padding(start = 9.dp), style = MaterialTheme.typography.titleMedium)
        Text("$checked / $total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ChecklistItem(name: String, checked: Boolean, onChecked: (Boolean) -> Unit, onDelete: () -> Unit) {
    Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked, onChecked)
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            IconButton(onDelete) { Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun EmptyChecklist(title: String, description: String) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.Inbox, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Column { Text(title, style = MaterialTheme.typography.bodyMedium); Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
