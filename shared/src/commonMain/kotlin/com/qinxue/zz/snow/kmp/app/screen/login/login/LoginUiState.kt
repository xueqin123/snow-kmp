package com.qinxue.zz.snow.kmp.app.screen.login.login

data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
) {
    val canLogin: Boolean
        get() = account.isNotBlank() && password.isNotBlank() && !isLoading
}

sealed interface LoginEvent {
    data object Success : LoginEvent
    data object Loading : LoginEvent
    data class Failed(val message: String?) : LoginEvent
}
