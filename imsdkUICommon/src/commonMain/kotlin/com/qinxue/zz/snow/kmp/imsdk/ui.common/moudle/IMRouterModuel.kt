package com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * 支持IM路由
 */
interface IMRouteAble {

    /**
     * 收集当前Module的Page
     */
    fun initPages(routeContext: RouteContext)
}

data class RouteContext(val scop: EntryProviderScope<NavKey>, val stack: NavBackStack<NavKey>)

