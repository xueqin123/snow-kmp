package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * 群成员表 DAO，对应 Flutter 版本的 `SnowIMGroupMemberDao`。
 *
 * Flutter 版本暂时也是空实现，后续群成员表查询放在这里。
 */
open class SnowIMGroupMemberDao(
    database: SnowDatabase,
    dbDispatcher: CoroutineDispatcher,
) : SnowIMDao(database, dbDispatcher)
