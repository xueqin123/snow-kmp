package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.db.Tb_group
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupDetail
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupEntity

/**
 * 群组表 DAO，对应 Flutter 版本的 `SnowIMGroupDao`。
 */
class SnowIMGroupDao(database: SnowDatabase) : SnowIMGroupMemberDao(database) {

    private val groupQueries get() = database.groupQueries

    /** 保存群组，group_id 冲突时整行替换。 */
    fun saveGroupEntity(group: GroupEntity) {
        groupQueries.insertOrReplaceGroup(
            groupId = group.groupId,
            name = group.detail.name,
            portrait = group.detail.portrait,
            conversationId = group.conversationId,
            status = 0L,
            updateDt = group.time,
        )
    }

    fun getGroupEntityByGroupId(groupId: String): GroupEntity? =
        groupQueries.selectGroupByGroupId(groupId).executeAsOneOrNull()?.toGroupEntity()

    fun getGroupDetailByConversationId(conversationId: String): GroupEntity? =
        groupQueries.selectGroupByConversationId(conversationId).executeAsOneOrNull()?.toGroupEntity()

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
