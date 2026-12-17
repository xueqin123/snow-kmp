package com.qinxue.zz.snow.kmp.app.modules

import com.qinxue.zz.snow.kmp.app.screen.HomeScreen
import com.qinxue.zz.snow.kmp.app.screen.login.LoginPage
import com.qinxue.zz.snow.kmp.app.screen.login.LoginRegisterScreen
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.HomeRoute
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.ImsdkHomeRoute
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.LoginRegisterRoute
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.LoginRoute

/**
 * app层的页面
 */
class AppRouteModule : IMRouteAble {
    override fun initPages(routeContext: RouteContext) {
        routeContext.scop.apply {
            entry<LoginRoute> {
                LoginPage(
                    onLoginSuccess = {
                        routeContext.stack.removeLastOrNull()
                        routeContext.stack.add(HomeRoute)
                    },
                    onRegister = { routeContext.stack.add(LoginRegisterRoute) },
                ) // 登录页面
            }
            entry<LoginRegisterRoute> {
                LoginRegisterScreen(
                    onRegister = { isSuccess ->
                        if (isSuccess) {
                            routeContext.stack.removeLastOrNull()
                        }
                    },
                    onBack = { routeContext.stack.removeLastOrNull() },
                ) // 注册页面
            }
            entry<HomeRoute> {
                HomeScreen(onOpenImsdk = { routeContext.stack.add(ImsdkHomeRoute) })
            }
        }
    }
}
