package com.qinxue.zz.snow.kmp.imsdk

import app.cash.sqldelight.db.SqlDriver

/**
 * 屏蔽平台提供通用上下文
 */
interface SnowIMContext {
    /**
     * 获取数据库
     */
    fun createDriver(databaseName: String): SqlDriver
}