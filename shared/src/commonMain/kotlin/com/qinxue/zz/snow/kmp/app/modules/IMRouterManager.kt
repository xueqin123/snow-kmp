package com.qinxue.zz.snow.kmp.app.modules

import com.qinxue.zz.snow.kmp.imsdk.ui.IMUIClient
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext

object IMRouterManager {
    val routerModules = mutableListOf<IMRouteAble>(
        AppRouteModule(), //app
        IMUIClient()      //uiSdk
    )

    fun collectPages(routeContext: RouteContext) {
        for (module in routerModules) {
            module.initPages(routeContext)
        }
    }

}