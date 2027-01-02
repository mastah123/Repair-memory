@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.Repair

private data class Event(val time: Long, val repair: Repair, val title: String)

/** Dated activity across every repair, newest first. */
@Composable
fun HistoryScreen(model: RepairViewModel, repairs: List<Repair>, onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val entries by remember { model.history() }.collectAsState(initial = emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    val byId = repairs.associateBy { it.id }
    val events = (entries.mapNotNull { e ->
        byId[e.repairId]?.let {
            val reading = "${e.actual} ${e.unit}".trim()
            val text = listOf(e.category, e.title, reading, e.component).filter(String::isNotEmpty)
            Event(e.time, it, text.joinToString(" · "))
        }
    } + repairs.flatMap {
        listOfNotNull(
            Event(it.created, it, "Repair started").takeIf { e -> e.time > 0 },
            Event(it.completed, it, "Finished: ${it.status}").takeIf { e -> e.time > 0 }
        )
    }).filter {
        "${it.title} ${it.repair.name} ${it.repair.model}".contains(query.trim(), ignoreCase = true)
    }.sortedByDescending { it.time }
    BackHandler(onBack = onBack)

    Scaffold(topBar = {
        TopAppBar(title = { Text("Repair history") }, navigationIcon = { TextButton(onBack) { Text("Back") } })
    }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Search history") }, singleLine = true)
                if (events.isEmpty()) Text("Nothing to show yet.", Modifier.padding(top = 16.dp))
            }
            items(events) { event ->
                Card(onClick = { onOpen(event.repair.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(formatDate(event.time), style = MaterialTheme.typography.labelMedium)
                        Text(event.title, style = MaterialTheme.typography.titleMedium)
                        Text(event.repair.name, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
