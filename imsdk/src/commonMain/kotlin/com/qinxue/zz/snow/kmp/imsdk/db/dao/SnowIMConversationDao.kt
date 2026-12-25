package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationInfo
import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationType
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.db.Tb_conversation
import com.qinxue.zz.snow.kmp.imsdk.db.entity.Conversation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 会话表 DAO，对应 Flutter 版本的 `SnowIMConversationDao`。
 *
 * 所有方法都是 suspend 方法，会在 [dbDispatcher] 上执行数据库操作。
 */
class SnowIMConversationDao(
    database: SnowDatabase,
    dbDispatcher: CoroutineDispatcher,
) : SnowIMDao(database, dbDispatcher) {

    private val conversationQueries get() = database.conversationQueries

    /** 批量保存会话，conversation_id 冲突时整行替换。 */
    suspend fun saveConversationList(conversationList: List<ConversationInfo>) = withContext(dbDispatcher) {
        database.transaction {
            conversationList.forEach { conversationInfo ->
                val lastContent = conversationInfo.lastContent
                conversationQueries.insertOrReplaceConversation(
                    conversationId = conversationInfo.conversationId,
                    type = conversationInfo.type.value.toLong(),
                    uidList = conversationInfo.uidList.joinToString(","),
                    groupId = conversationInfo.groupId,
                    readMsgId = conversationInfo.readMsgId,
                    lastId = lastContent?.id ?: 0L,
                    lastUid = lastContent?.uid ?: "",
                    lastType = lastContent?.type ?: "",
                    lastContent = lastContent?.content ?: "",
                    lastTime = lastContent?.time ?: 0L,
                    time = conversationInfo.time,
                )
            }
        }
    }

    /** 查询全部会话，按最后一条消息时间倒序。 */
    suspend fun getConversationAllList(): List<Conversation> = withContext(dbDispatcher) {
        conversationQueries.selectAllConversations().executeAsList().map { it.toConversation() }
    }

    /** 查询单聊会话中 uid_list 包含 targetId 的会话。 */
    suspend fun getSingleConversationByTarget(targetId: String): Conversation? = withContext(dbDispatcher) {
        conversationQueries.selectSingleConversationByTarget(
            type = ConversationType.SINGLE.value.toLong(),
            uidListLike = "%$targetId%",
        ).executeAsOneOrNull()?.toConversation()
    }

    suspend fun getConversationByConversationId(conversationId: String): Conversation? = withContext(dbDispatcher) {
        conversationQueries.selectConversationByConversationId(conversationId)
            .executeAsOneOrNull()
            ?.toConversation()
    }

    private fun Tb_conversation.toConversation(): Conversation = Conversation(
        conversationId = conversation_id,
        type = type?.let { ConversationType.fromValue(it.toInt()) } ?: ConversationType.SINGLE,
        uidList = uid_list?.split(",")?.filter { it.isNotEmpty() }.orEmpty(),
        groupId = group_id ?: "",
        readMsgId = read_msg_id ?: 0L,
        lastId = last_id ?: 0L,
        lastUid = last_uid ?: "",
        lastType = last_type ?: "",
        lastContent = last_content ?: "",
        lastTime = last_time ?: 0L,
        time = time ?: 0L,
    )
}
