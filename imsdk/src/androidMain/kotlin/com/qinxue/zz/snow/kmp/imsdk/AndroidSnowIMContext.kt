package com.qinxue.zz.snow.kmp.imsdk

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class AndroidSnowIMContext(private val context: Context) :SnowIMContext{
    override val dbDispatcher: CoroutineDispatcher =  Dispatchers.IO.limitedParallelism(1, "SnowIMDb")

    override fun createDriver(databaseName: String): SqlDriver {
        return AndroidSqliteDriver(SnowDatabase.Schema,context.applicationContext,databaseName)
    }
}
