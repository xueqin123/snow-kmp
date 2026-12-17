package com.qinxue.zz.snow.kmp.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.qinxue.zz.snow.kmp.app.modules.IMRouterManager
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.HomeRoute
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.IMNavConfig
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.ImsdkHomeRoute
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.LoginRoute


@Composable
@Preview
fun App() {
    MaterialTheme {
        val backStack = rememberNavBackStack(IMNavConfig, LoginRoute)
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider = entryProvider {
                IMRouterManager.collectPages(RouteContext(this, backStack)) //收集各个module页面
            },
        )
    }
}
