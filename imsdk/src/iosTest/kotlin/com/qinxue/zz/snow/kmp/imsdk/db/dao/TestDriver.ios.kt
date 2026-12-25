package com.qinxue.zz.snow.kmp.imsdk.db.dao

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.inMemoryDriver
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase

internal actual fun createTestDriver(): SqlDriver = inMemoryDriver(SnowDatabase.Schema)
