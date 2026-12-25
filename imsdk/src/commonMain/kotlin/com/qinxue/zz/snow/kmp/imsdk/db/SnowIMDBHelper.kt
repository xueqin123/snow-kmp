package com.qinxue.zz.snow.kmp.imsdk.db

import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext

/**
 * IM 本地数据库入口。
 *
 * 平台入口只需要创建一次 `SnowIMContext` 并传进来：
 *
 * - Android：`SnowIMDBHelper(AndroidSnowIMContext(applicationContext))`
 * - iOS：`SnowIMDBHelper(IosSnowIMContext())`
 *
 * 同一个 appid + uid 会复用同一个 [SnowDatabase] 实例。
 */
class SnowIMDBHelper(
    private val snowContext: SnowIMContext,
) {

    private val databaseMap = mutableMapOf<String, SnowDatabase>()

    fun getDataBase(appid: String, uid: String): SnowDatabase {
        val databaseName = databaseName(appid, uid)
        return databaseMap.getOrPut(databaseName) {
            SnowDatabase(snowContext.createDriver(databaseName))
        }
    }

    private fun databaseName(appid: String, uid: String): String = "${appid}_${uid}_im.db"

}
