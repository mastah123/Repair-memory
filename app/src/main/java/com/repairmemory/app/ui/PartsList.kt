package com.repairmemory.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item {
            OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth(), label = { Text("Part or tool") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!tool, { tool = false }, { Text("Part") })
                FilterChip(tool, { tool = true }, { Text("Tool") })
                Button(
                    {
                        cleanName(text)?.let { model.addItem(Item(repairId = repairId, name = it, tool = tool)) }
                        text = ""
                    },
                    enabled = cleanName(text) != null
                ) { Text("Add") }
            }
        }
        items(items, key = { it.id }) { item ->
            ListItem(
                headlineContent = { Text(item.name) },
                supportingContent = { Text(if (item.tool) "Tool" else "Part") },
                leadingContent = { Checkbox(item.checked, { model.update(item.copy(checked = it)) }) },
                trailingContent = { TextButton({ model.delete(item) }) { Text("Remove") } }
            )
        }
    }
}
