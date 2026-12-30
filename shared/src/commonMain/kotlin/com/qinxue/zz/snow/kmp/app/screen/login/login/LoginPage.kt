package com.qinxue.zz.snow.kmp.app.screen.login.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun LoginPage(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onSettingClick: () -> Unit,
    viewModel: LoginViewModel = viewModel { LoginViewModel() },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event === LoginEvent.Success) {
                onLoginSuccess()
            }else if(event is LoginEvent.Failed){
                snackbarHostState.showSnackbar(event.message ?: "")
            }
        }
    }

    LoginScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAccountChange = viewModel::onAccountChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onRegister = onRegisterClick,
        onSettingClick = onSettingClick
    )
}
