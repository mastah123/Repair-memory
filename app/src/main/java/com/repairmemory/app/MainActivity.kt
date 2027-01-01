package com.repairmemory.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.repairmemory.app.ui.*

class MainActivity : ComponentActivity() {
    private val model: RepairViewModel by viewModels()

    override fun onStop() {
        if (!isChangingConfigurations) model.stopAudio()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                var openId by rememberSaveable { mutableStateOf<Long?>(null) }
                val repairs by model.repairs.collectAsState(initial = emptyList())
                val id = openId
                if (id == null) {
                    RepairListScreen(model, repairs) { openId = it }
                } else {
                    BackHandler { openId = null }
                    val name = repairs.firstOrNull { it.id == id }?.name.orEmpty()
                    StepsScreen(model, id, name) { openId = null }
                }
            }
        }
    }
}
