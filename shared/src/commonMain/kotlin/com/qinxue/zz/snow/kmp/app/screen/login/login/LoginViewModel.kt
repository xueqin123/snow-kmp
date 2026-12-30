package com.qinxue.zz.snow.kmp.app.screen.login.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.network.api.auth.AuthApi
import com.qinxue.zz.snow.kmp.app.network.base.isSuccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authApi: AuthApi = AuthApi(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    private val _loginResultEvents = MutableSharedFlow<LoginEvent>(extraBufferCapacity = 1)

    val uiState = _uiState.asStateFlow()
    val events = _loginResultEvents.asSharedFlow()

    fun onAccountChange(value: String) {
        _uiState.update { it.copy(account = value) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun login() {
        val state = _uiState.value
        if (!state.canLogin) return
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val ret = authApi.login(username = state.account, password = state.password)
            _loginResultEvents.emit(LoginEvent.Loading)
            SnowAppLog.w("LoginViewModel,login ret:${ret}")
            if (ret.isSuccess()) {
                _uiState.update { it.copy(isLoading = false) }
                _loginResultEvents.emit(LoginEvent.Success)
            } else {
                _uiState.update { it.copy(isLoading = false) }
                _loginResultEvents.emit(LoginEvent.Failed(ret.msg))
            }
        }
    }
}
