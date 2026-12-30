package com.qinxue.zz.snow.kmp.app.screen.debug

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DebugPage(
    onBackClick: () -> Unit,
    viewModel: DebugViewModel = viewModel { DebugViewModel() }
) {
    val state: DebugState by viewModel.state.collectAsStateWithLifecycle()

    DebugScreen(
        state = state,
        onEnvChanged = viewModel::onEnvChanged,
        onBackClick = onBackClick,
    )
}
