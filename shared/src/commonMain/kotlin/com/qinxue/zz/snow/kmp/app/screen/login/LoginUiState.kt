package com.qinxue.zz.snow.kmp.app.screen.login

data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val canLogin: Boolean
        get() = account.isNotBlank() && password.isNotBlank() && !isLoading
}

sealed interface LoginEvent {
    data object Success : LoginEvent
}
