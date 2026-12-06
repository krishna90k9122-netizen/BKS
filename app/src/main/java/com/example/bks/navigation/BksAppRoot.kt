package com.example.bks.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bks.data.BksCustomerViewModel
import com.example.bks.ui.theme.BKSTheme

/**
 * Root entry point for the BKS Customer Application.
 * Wraps the entire app in the user's persisted Light / Dark / System theme.
 */
@Composable
fun BksAppRoot(
    customerViewModel: BksCustomerViewModel = viewModel()
) {
    val uiState by customerViewModel.uiState.collectAsState()

    BKSTheme(themeMode = uiState.themeMode) {
        CustomerNavGraph(viewModel = customerViewModel)
    }
}
