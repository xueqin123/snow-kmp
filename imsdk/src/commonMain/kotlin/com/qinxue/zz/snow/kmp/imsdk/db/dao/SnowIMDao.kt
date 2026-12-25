package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase

/**
 * 所有 DAO 的基类，对应 Flutter 版本的 `SnowIMDao`。
 */
abstract class SnowIMDao(
    protected val database: SnowDatabase,
)
