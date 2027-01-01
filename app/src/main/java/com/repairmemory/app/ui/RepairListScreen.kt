@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.Repair

@Composable
fun RepairListScreen(model: RepairViewModel, repairs: List<Repair>, onOpen: (Long) -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Repair?>(null) }
    var deleting by remember { mutableStateOf<Repair?>(null) }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Repair Memory") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton({ adding = true }) { Text("New repair") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 88.dp)) {
            if (repairs.isEmpty()) item {
                Text("No repairs yet. Tap New repair before you remove the first screw.", Modifier.padding(16.dp))
            }
            items(repairs, key = { it.id }) { repair ->
                ListItem(
                    headlineContent = { Text(repair.name) },
                    modifier = Modifier.clickable { onOpen(repair.id) },
                    trailingContent = {
                        Row {
                            TextButton({ renaming = repair }) { Text("Rename") }
                            TextButton({ deleting = repair }) { Text("Delete") }
                        }
                    }
                )
            }
        }
    }
    if (adding) NameDialog("New repair", "", { adding = false }) { model.addRepair(it) }
    renaming?.let { r -> NameDialog("Rename repair", r.name, { renaming = null }) { model.rename(r, it) } }
    deleting?.let { r -> ConfirmDialog("Delete ${r.name}?", { deleting = null }) { model.delete(r) } }
}
