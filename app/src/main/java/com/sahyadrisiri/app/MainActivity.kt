package com.sahyadrisiri.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sahyadrisiri.app.domain.model.AuthState
import com.sahyadrisiri.app.ui.auth.AuthViewModel
import com.sahyadrisiri.app.ui.theme.SahyadriSiriTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SahyadriSiriTheme {
                val uiState by authViewModel.uiState.collectAsState()
                when (uiState.authState) {
                    is AuthState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = com.sahyadrisiri.app.ui.theme.SahyadriBlue)
                        }
                    }
                    else -> com.sahyadrisiri.app.ui.navigation.SahyadriNavGraph()
                }
            }
        }
    }
}