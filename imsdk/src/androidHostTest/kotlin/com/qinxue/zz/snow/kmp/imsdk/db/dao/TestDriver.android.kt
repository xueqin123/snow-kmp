package com.qinxue.zz.snow.kmp.imsdk.db.dao

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase

internal actual fun createTestDriver(): SqlDriver {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    SnowDatabase.Schema.create(driver)
    return driver
}
