package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.SnowIMClient

class SnowIMUIClientImp(private val uiContext: SnowIMUIContext) : SnowIMUIClient {
    val imClient: SnowIMClient = SnowIMClient.create(uiContext.getSnowIMContext())

    override suspend fun login(uid: String, token: String, appId: String) {
        imClient.login(uid, token, appId)
    }

    override fun logOut() {
        imClient.logOut()
    }
}
