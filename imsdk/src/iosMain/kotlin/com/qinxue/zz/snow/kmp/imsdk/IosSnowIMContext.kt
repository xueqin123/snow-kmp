package com.qinxue.zz.snow.kmp.imsdk

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase

class IosSnowIMContext : SnowIMContext {
    override fun createDriver(databaseName: String): SqlDriver =
        NativeSqliteDriver(SnowDatabase.Schema, databaseName,)
}