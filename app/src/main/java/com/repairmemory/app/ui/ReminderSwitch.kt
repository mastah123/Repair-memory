package com.repairmemory.app.ui

import android.Manifest
import android.app.NotificationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.repairmemory.app.Reminders
import android.os.Build

@Composable
fun ReminderSwitch() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(Reminders.isOn(context)) }
    fun enable() {
        if (context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) {
            Reminders.set(context, true)
            on = true
        } else {
            Toast.makeText(context, "Turn on notifications in Settings first", Toast.LENGTH_LONG).show()
        }
    }
    val permission = rememberLauncherForActivityResult(RequestPermission()) { enable() }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Weekly unfinished-repair reminder", Modifier.weight(1f))
        Switch(on, { wanted ->
            if (!wanted) {
                Reminders.set(context, false)
                on = false
            } else if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            else enable()
        })
    }
}
