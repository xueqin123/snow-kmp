package com.qinxue.zz.snow.kmp.app.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.network.ApiError
import com.qinxue.zz.snow.kmp.app.network.ApiResult
import com.qinxue.zz.snow.kmp.app.network.api.auth.AuthApi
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
                            errorMessage = result.error.toLoginMessage(),
                        )
                    }
                }
            }
        }
    }
}

private fun ApiError.toLoginMessage(): String =
    when (this) {
        is ApiError.Business ->
            when (code) {
                10101 -> "密码不能为空"
                10102 -> "账号不能为空"
                10103 -> "账号不存在"
                10104 -> "账号或密码错误"
                10105 -> "账号已被禁用"
                else -> msg ?: "登录失败（错误码 $code）"
            }

        is ApiError.Timeout -> "请求超时，请稍后重试"
        is ApiError.Network -> "网络连接失败，请检查网络"
        is ApiError.Http -> "服务异常（HTTP $statusCode）"
        is ApiError.Serialization -> "数据解析失败，请稍后重试"
        is ApiError.Unknown -> "登录失败，请稍后重试"
    }
