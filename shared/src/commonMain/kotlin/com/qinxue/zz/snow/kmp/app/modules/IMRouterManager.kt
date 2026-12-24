package com.qinxue.zz.snow.kmp.app.modules

import com.qinxue.zz.snow.kmp.imsdk.ui.SnowIMUIClient
import com.qinxue.zz.snow.kmp.imsdk.ui.SnowIMUIContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.route.IMUIRouter

object IMRouterManager {
    private var routerModules: List<IMRouteAble>? = null

    fun collectPages(routeContext: RouteContext) {
        routerModules = listOf(
            AppRouteModule(), //app
            IMUIRouter() //imUI
        )
        routerModules.orEmpty().forEach { module ->
            module.initPages(routeContext)
        }
    }
}
