package com.qinxue.zz.snow.kmp.imsdk.ui

interface SnowIMUIClient  {

    /**
     * 创建一个新im实例
     */
    companion object{
        fun create(snowContext: SnowIMUIContext): SnowIMUIClient {
            return SnowIMUIClientImp(snowContext)
        }
    }

    suspend fun login(uid: String, token: String, appId: String)
    fun logOut()

}
