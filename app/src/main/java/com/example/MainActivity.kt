package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ui.HabitViewModel
import com.example.ui.MainScreen
import com.example.ui.theme.HabitForgeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val app = application as HabitForgeApp
    val factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HabitViewModel(app.repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
    val viewModel = ViewModelProvider(this, factory)[HabitViewModel::class.java]

    setContent {
      HabitForgeTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
          MainScreen(viewModel, modifier = Modifier.padding(innerPadding))
        }
      }
    }
  }
}
