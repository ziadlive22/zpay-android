package com.zpay.wallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zpay.wallet.ui.navigation.ZPayAppRoot
import com.zpay.wallet.ui.theme.ZPayTheme
import com.zpay.wallet.ui.viewmodel.ZPayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ZPayApplication
        setContent {
            val viewModel: ZPayViewModel = viewModel(
                factory = ZPayViewModel.factory(app.repository)
            )
            val uiState by viewModel.uiState.collectAsState()
            ZPayTheme(
                themeMode = uiState.preferences.themeMode,
                reducedTransparency = uiState.preferences.reducedTransparency,
                reducedMotion = uiState.preferences.reducedMotion
            ) {
                ZPayAppRoot(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}
