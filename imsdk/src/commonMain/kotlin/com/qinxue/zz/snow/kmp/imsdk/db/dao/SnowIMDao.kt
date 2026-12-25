package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * 所有 DAO 的基类，对应 Flutter 版本的 `SnowIMDao`。
 *
 * DAO 的查询方法都是 suspend 方法，统一通过 [dbDispatcher] 切换到后台线程执行。
 *
 * @param dbDispatcher 数据库操作使用的调度器，默认 [Dispatchers.Default]；
 *                     平台层可以通过 DAO 的构造参数注入合适的 IO 调度器。
 */
abstract class SnowIMDao(
    protected val database: SnowDatabase,
    protected val dbDispatcher: CoroutineDispatcher,
)
