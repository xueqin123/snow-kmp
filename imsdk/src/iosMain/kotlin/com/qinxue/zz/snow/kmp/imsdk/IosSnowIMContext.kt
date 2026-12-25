package com.qinxue.zz.snow.kmp.imsdk

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * iOS 平台上下文。
 *
 * 数据库调度器使用 [SnowIMContext.dbDispatcher] 的默认值 `Dispatchers.Default`（Native 上是多线程池），
 * 需要指定其他调度器时，可以通过 `SnowIMDaoManager.init` 的 `dbDispatcher` 参数注入。
 */
class IosSnowIMContext : SnowIMContext {
    override fun createDriver(databaseName: String): SqlDriver =
        NativeSqliteDriver(SnowDatabase.Schema, databaseName,)
    override val dbDispatcher: CoroutineDispatcher = Dispatchers.Default.limitedParallelism(1, "SnowIMDb")
}
