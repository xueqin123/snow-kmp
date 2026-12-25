package com.qinxue.zz.snow.kmp.imsdk

import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * 屏蔽平台提供通用上下文
 */
interface SnowIMContext {
    /**
     * 获取数据库Driver
     */
    fun createDriver(databaseName: String): SqlDriver

    /**
     * 数据库操作使用的调度器。
     *
     * 平台实现可以覆盖为 IO 调度器，默认使用 [Dispatchers.Default]。
     */
    val dbDispatcher: CoroutineDispatcher
        get() = Dispatchers.Default
}
