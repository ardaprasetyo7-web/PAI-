package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.PaiAttendNavHost
import com.example.ui.theme.PaiAttendTheme
import com.example.ui.viewmodel.PaiAttendViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PaiAttendViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PaiAttendTheme(darkTheme = uiState.darkModeEnabled) {
                PaiAttendNavHost(
                    state = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}
