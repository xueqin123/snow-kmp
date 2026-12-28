package com.qinxue.zz.snow.kmp.app.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import com.qinxue.zz.snow.kmp.app.network.api.auth.AuthApi
import com.qinxue.zz.snow.kmp.app.network.base.toErrorMessage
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
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun onAccountChange(value: String) {
        SnowAppLog.d("LoginViewModel,onAccountChange length:${value.length}")
        _uiState.update { it.copy(account = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        SnowAppLog.d("LoginViewModel,onPasswordChange length:${value.length}")
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        val state = _uiState.value
        if (!state.canLogin) return

        SnowAppLog.d("LoginViewModel,login account:${state.account}")
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = authApi.login(username = state.account, password = state.password)) {
                is ApiResult.Success -> {
                    SnowAppLog.i("LoginViewModel,login success uid:${result.data.uid}")
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(LoginEvent.Success)
                }

                is ApiResult.Failure -> {
                    SnowAppLog.w("LoginViewModel,login failed error:${result.error}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.toErrorMessage(),
                        )
                    }
                }
            }
        }
    }
}
