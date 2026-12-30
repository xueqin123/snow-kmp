package com.qinxue.zz.snow.kmp.app.screen.debug

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qinxue.zz.snow.kmp.app.network.env.Env
import org.jetbrains.compose.resources.painterResource
import snow_client_kmp.shared.generated.resources.Res
import snow_client_kmp.shared.generated.resources.ic_arrow_back_ios

@Composable
fun DebugScreen(
    state: DebugState,
    onEnvChanged: (env: Env) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "调试",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back_ios),
                            contentDescription = "返回",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Env.entries.forEach { env ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = { onEnvChanged(env) })
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = state.env == env,
                        onClick = null,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(env.name, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
