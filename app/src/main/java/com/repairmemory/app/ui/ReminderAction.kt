package com.repairmemory.app.ui

import android.Manifest
import android.app.NotificationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.repairmemory.app.Reminders
import android.os.Build

@Composable
fun rememberReminderAction(): MenuAction {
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
    return MenuAction(if (on) "Turn off weekly reminder" else "Turn on weekly reminder") {
        if (on) {
            Reminders.set(context, false)
            on = false
        } else if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else enable()
    }
}
