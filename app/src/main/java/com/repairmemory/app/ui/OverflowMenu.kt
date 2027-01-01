package com.repairmemory.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

data class MenuAction(val label: String, val enabled: Boolean = true, val run: () -> Unit)

@Composable
fun OverflowMenu(description: String, actions: List<MenuAction>) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton({ open = true }, Modifier.semantics { contentDescription = description }) {
            Icon(Icons.Default.MoreVert, contentDescription = description)
        }
        DropdownMenu(open, { open = false }) {
            actions.forEach { action ->
                DropdownMenuItem(text = { Text(action.label) }, enabled = action.enabled, onClick = { open = false; action.run() })
            }
        }
    }
}
