package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext
import com.qinxue.zz.snow.kmp.imsdk.db.SnowIMDBHelper
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlin.reflect.KClass

/**
 * DAO 管理器，对应 Flutter 版本的 `SnowIMDaoManager`。
 *
 * 初始化后可以通过 `getDao<SnowIMConversationDao>()` 获取对应的 DAO。
 */
class SnowIMDaoManager {

    private val daoMaps = mutableMapOf<KClass<out SnowIMDao>, SnowIMDao>()


    /**
     * 按 appid + uid 打开数据库并初始化所有 DAO。
     *
     * 数据库调度器默认取 [SnowIMContext.dbDispatcher]（Android 平台实现为 IO 调度器）。
     */
    fun init(
        snowContext: SnowIMContext,
        appid: String,
        uid: String,
        dbDispatcher: CoroutineDispatcher = snowContext.dbDispatcher,
    ) {
        daoMaps.clear()
        val database = SnowIMDBHelper(snowContext).getDataBase(appid, uid)
        putDao(SnowIMConversationDao(database, dbDispatcher))
        putDao(SnowIMMessageDao(database, uid, dbDispatcher))
        putDao(SnowIMGroupDao(database, dbDispatcher))
    }

    fun <T : SnowIMDao> getDao(type: KClass<T>): T {
        val dao = daoMaps[type] ?: error("SnowIMDaoManager 尚未初始化，找不到 ${type.simpleName}")
        @Suppress("UNCHECKED_CAST")
        return dao as T
    }

    inline fun <reified T : SnowIMDao> getDao(): T = getDao(T::class)

    private fun putDao(dao: SnowIMDao) {
        daoMaps[dao::class] = dao
    }
}
