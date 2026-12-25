package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.db.Tb_group
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupDetail
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * 群组表 DAO，对应 Flutter 版本的 `SnowIMGroupDao`。
 *
 * 所有方法都是 suspend 方法，会在 [dbDispatcher] 上执行数据库操作。
 */
class SnowIMGroupDao(
    database: SnowDatabase,
    dbDispatcher: CoroutineDispatcher,
) : SnowIMGroupMemberDao(database, dbDispatcher) {

    private val groupQueries get() = database.groupQueries

    /** 保存群组，group_id 冲突时整行替换。 */
    suspend fun saveGroupEntity(group: GroupEntity) = withContext(dbDispatcher) {
        groupQueries.insertOrReplaceGroup(
            groupId = group.groupId,
            name = group.detail.name,
            portrait = group.detail.portrait,
            conversationId = group.conversationId,
            status = 0L,
            updateDt = group.time,
        )
    }

    suspend fun getGroupEntityByGroupId(groupId: String): GroupEntity? = withContext(dbDispatcher) {
        groupQueries.selectGroupByGroupId(groupId).executeAsOneOrNull()?.toGroupEntity()
    }

    suspend fun getGroupDetailByConversationId(conversationId: String): GroupEntity? = withContext(dbDispatcher) {
        groupQueries.selectGroupByConversationId(conversationId).executeAsOneOrNull()?.toGroupEntity()
    }

    private fun Tb_group.toGroupEntity(): GroupEntity = GroupEntity(
        groupId = group_id,
        conversationId = conversation_id,
        detail = GroupDetail(
            groupId = group_id,
            name = name ?: "",
            portrait = portrait ?: "",
        ),
        time = update_dt ?: "",
    )
}
