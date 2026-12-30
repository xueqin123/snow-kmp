package com.qinxue.zz.snow.kmp.app.screen

import com.qinxue.zz.snow.kmp.app.screen.debug.DebugPage
import com.qinxue.zz.snow.kmp.app.screen.debug.DebugScreen
import com.qinxue.zz.snow.kmp.app.screen.home.HomePage
import com.qinxue.zz.snow.kmp.app.screen.login.login.LoginPage
import com.qinxue.zz.snow.kmp.app.screen.login.register.LoginRegisterPage
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.DebugNavKey
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.HomNavKey
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.LoginRegisterNavKey
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.LoginNavKey

/**
 * app层的页面
 */
class AppRouteModule : IMRouteAble {
    override fun initPages(routeContext: RouteContext) {
        routeContext.scop.apply {
            entry<DebugNavKey> {
                DebugPage(
                    onBackClick = { routeContext.stack.removeLastOrNull() },
                )
            }
            entry<LoginNavKey> {
                LoginPage(
                    onLoginSuccess = {
                        routeContext.stack.removeLastOrNull()
                        routeContext.stack.add(HomNavKey)
                    },
                    onRegisterClick = {
                        routeContext.stack.add(LoginRegisterNavKey)
                    },
                    onSettingClick = {
                        routeContext.stack.add(DebugNavKey)
                    }

                ) // 登录页面
            }
            entry<LoginRegisterNavKey> {
                LoginRegisterPage(
                    onRegisterSuccess = {
                        routeContext.stack.removeLastOrNull()
                    },
                    onBack = { routeContext.stack.removeLastOrNull() },
                ) // 注册页面
            }
            entry<HomNavKey> {
                HomePage(
                    onBackClick = { routeContext.stack.removeLastOrNull() },
                )
            }
        }
    }
}
