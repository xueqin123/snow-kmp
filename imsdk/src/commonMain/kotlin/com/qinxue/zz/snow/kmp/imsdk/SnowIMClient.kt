package com.qinxue.zz.snow.kmp.imsdk

abstract class SnowIMClient(private val snowContext: SnowIMContext) {
    /**
     * 创建一个新im实例
     */
    companion object{
        fun createInstance(snowContext: SnowIMContext): SnowIMClient {
            return SnowIMClientImp(snowContext)
        }
    }

    abstract fun login()

    abstract fun logOut()
}
