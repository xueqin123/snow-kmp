package com.qinxue.zz.snow.kmp.app.screen.debug

import androidx.lifecycle.ViewModel
import com.qinxue.zz.snow.kmp.app.network.env.Env
import com.qinxue.zz.snow.kmp.app.screen.debug.sp.EnvSp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DebugViewModel : ViewModel() {
    private val _state = MutableStateFlow(DebugState(env = Env.fromCode(EnvSp.env)))
    val state = _state.asStateFlow()
    fun onEnvChanged(env: Env) {
        this._state.update { it.copy(env = env) }
        EnvSp.env = env.value
    }
}