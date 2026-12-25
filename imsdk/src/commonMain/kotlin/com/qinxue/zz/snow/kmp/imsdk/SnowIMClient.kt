package com.qinxue.zz.snow.kmp.imsdk

interface SnowIMClient {
    /**
     * 创建一个新im实例
     */
    companion object {
        fun create(snowContext: SnowIMContext): SnowIMClient {
            return SnowIMClientImp(snowContext)
        }
    }

    suspend fun login(uid: String, token: String, appId: String)

    fun logOut()
}
