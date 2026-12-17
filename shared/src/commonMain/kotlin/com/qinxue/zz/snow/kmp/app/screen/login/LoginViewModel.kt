package com.qinxue.zz.snow.kmp.app.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.thread.ThreadUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun onAccountChange(value: String) {
        SnowAppLog.d("LoginViewModel,onAccountChange value:${value}")
        _uiState.update { it.copy(account = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        SnowAppLog.d("LoginViewModel,onPasswordChange value:${value}")
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        val state = _uiState.value
        if (!state.canLogin) return
        SnowAppLog.d("LoginViewModel,login state:${state} ${ThreadUtils.currentThreadInfo().isMainThread}")
        viewModelScope.launch {
            SnowAppLog.d("LoginViewModel,viewModelScope state:${state} ${ThreadUtils.currentThreadInfo().isMainThread}")
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // TODO: 注入 AuthRepository，在这里调用真实登录接口
            _uiState.update { it.copy(isLoading = false) }
            _events.emit(LoginEvent.Success)
        }
    }
}
