package com.qinxue.zz.snow.kmp.app.screen.login.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qinxue.zz.snow.kmp.app.network.api.user.UserApi
import com.qinxue.zz.snow.kmp.app.network.base.isSuccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginRegisterViewModel(private val userApi: UserApi = UserApi()) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginRegisterUIState())
    private val _events = MutableSharedFlow<RegisterEvent>()
    val uiState = _uiState.asStateFlow()
    val events = _events.asSharedFlow()

    fun onRegisterClick(account: String, password: String) {
        viewModelScope.launch {
            val ret = userApi.createUser(account, password)
            if (!ret.isSuccess()) {
                _uiState.update { it.copy(errorMsg = ret.msg ?: "") }
                _events.emit(RegisterEvent.Success)
            } else {
                _events.emit(RegisterEvent.Failed(ret.msg))
            }
        }
    }
}