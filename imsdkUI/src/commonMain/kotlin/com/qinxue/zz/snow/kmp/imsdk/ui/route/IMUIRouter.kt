package com.qinxue.zz.snow.kmp.imsdk.ui.route

import com.qinxue.zz.snow.kmp.imsdk.ui.ImsdkHomeScreen
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.ImsdkHomeNavKey

class IMUIRouter : IMRouteAble {
    override fun initPages(routeContext: RouteContext) {
        routeContext.scop.apply {
            entry<ImsdkHomeNavKey> {
                ImsdkHomeScreen(onBack = { routeContext.stack.removeLast() })
            }
        }
    }
}