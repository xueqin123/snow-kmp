package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext
import com.qinxue.zz.snow.kmp.imsdk.db.SnowIMDBHelper
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import kotlin.reflect.KClass

/**
 * DAO 管理器，对应 Flutter 版本的 `SnowIMDaoManager`。
 *
 * 初始化后可以通过 `getDao<SnowIMConversationDao>()` 获取对应的 DAO。
 */
object SnowIMDaoManager {

    private val daoMaps = mutableMapOf<KClass<out SnowIMDao>, SnowIMDao>()

    /**
     * 用已有的数据库实例初始化所有 DAO。
     *
     * @param selfUid 当前登录用户 id，用于计算消息方向。
     */
    fun init(database: SnowDatabase, selfUid: String = "") {
        daoMaps.clear()
        putDao(SnowIMConversationDao(database))
        putDao(SnowIMMessageDao(database, selfUid))
        putDao(SnowIMGroupDao(database))
    }

    /** 按 appid + uid 打开数据库并初始化所有 DAO。 */
    fun init(snowContext: SnowIMContext, appid: String, uid: String) {
        init(SnowIMDBHelper(snowContext).getDataBase(appid, uid), uid)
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
