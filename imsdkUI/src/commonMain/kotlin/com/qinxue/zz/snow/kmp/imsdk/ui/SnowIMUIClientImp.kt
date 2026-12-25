package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.SnowIMClient

class SnowIMUIClientImp(private val uiContext: SnowIMUIContext) : SnowIMUIClient {
    val imClient: SnowIMClient = SnowIMClient.create(uiContext.getSnowIMContext())

    override fun login() {
        imClient.login()
    }

    override fun logOut() {
        imClient.logOut()
    }
}