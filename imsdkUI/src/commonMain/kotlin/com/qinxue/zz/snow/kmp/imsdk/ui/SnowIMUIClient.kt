package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.SnowIMClient
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.IMRouteAble
import com.qinxue.zz.snow.kmp.imsdk.ui.common.moudle.RouteContext
import com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation.ImsdkHomeRoute

class SnowIMUIClient(private val uiContext: SnowIMUIContext)  {
    val imClient: SnowIMClient = SnowIMClient.createInstance(uiContext.getSnowIMContext())

    fun login() {
        imClient.login()
    }

    fun logOut() {
        imClient.logOut()
    }

}