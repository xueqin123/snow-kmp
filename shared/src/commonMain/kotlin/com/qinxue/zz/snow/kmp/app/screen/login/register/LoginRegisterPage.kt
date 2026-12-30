package com.qinxue.zz.snow.kmp.app.screen.login.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginRegisterPage(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: LoginRegisterViewModel = viewModel { LoginRegisterViewModel() }
) {
    val state: LoginRegisterUIState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event === RegisterEvent.Success) {
                onRegisterSuccess()
            }
        }
    }

    LoginRegisterScreen(
        state = state,
        onBack = onBack,
        onRegisterClick = viewModel::onRegisterClick
    )
}