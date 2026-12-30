package com.qinxue.zz.snow.kmp.app.screen.login.register

data class LoginRegisterUIState(
    val errorMsg: String = ""
)
sealed interface RegisterEvent {
    data object Success : RegisterEvent
    data object Loading : RegisterEvent
    data class Failed(val message: String?) : RegisterEvent
}
