package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.ImsdkHomeRoute

class IMUIClient : IMRouteAble {

    override fun initPages(routeContext: RouteContext) {
        routeContext.scop.apply {
            entry<ImsdkHomeRoute> {
                ImsdkHomeScreen(onBack = { routeContext.stack.removeLast() })
            }
        }
    }
}