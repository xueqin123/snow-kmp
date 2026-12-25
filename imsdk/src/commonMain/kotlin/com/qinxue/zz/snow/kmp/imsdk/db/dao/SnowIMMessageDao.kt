package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.common.message.MessageContent
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.db.Tb_message
import com.qinxue.zz.snow.kmp.imsdk.message.CustomMessage
import com.qinxue.zz.snow.kmp.imsdk.message.Direction
import com.qinxue.zz.snow.kmp.imsdk.message.MessageManager
import com.qinxue.zz.snow.kmp.imsdk.message.ReadStatus
import com.qinxue.zz.snow.kmp.imsdk.message.SendStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 消息表 DAO，对应 Flutter 版本的 `SnowIMMessageDao`。
 *
 * 所有方法都是 suspend 方法，会在 [dbDispatcher] 上执行数据库操作。
 *
 * @param selfUid 当前登录用户 id，用于把 from_uid 换算成消息方向 [Direction]。
 */
class SnowIMMessageDao(
    database: SnowDatabase,
    private val selfUid: String = "",
    dbDispatcher: CoroutineDispatcher,
) : SnowIMDao(database, dbDispatcher) {

    private val messageQueries get() = database.messageQueries

    /**
     * 批量保存历史消息。
     *
     * 先把消息按 id 倒序排列，前 [unReadCount] 条标记为未读，其余标记为已读；
     * message_id 已存在时忽略（INSERT OR IGNORE）。
     */
    suspend fun saveSnowMessageList(
        conversationId: String,
        snowMessageList: List<MessageContent>,
        unReadCount: Int,
    ) = withContext(dbDispatcher) {
        val sortedList = snowMessageList.sortedByDescending { it.id }
        database.transaction {
            sortedList.forEachIndexed { index, message ->
                val readStatus = if (index < unReadCount) ReadStatus.UNREAD else ReadStatus.READ
                messageQueries.insertIgnoreMessage(
                    messageId = message.id,
                    fromUid = message.uid,
                    conversationId = conversationId,
                    messageType = message.type,
                    content = message.content,
                    time = message.time,
                    status = SendStatus.SUCCESS.ordinal.toLong(),
                    readStatus = readStatus.ordinal.toLong(),
                )
            }
        }
    }

    /** 保存收到的消息，message_id 已存在时整行替换并标记为未读。 */
    suspend fun saveReceiveSnowMessage(conversationId: String, message: MessageContent) = withContext(dbDispatcher) {
        messageQueries.insertOrReplaceMessage(
            messageId = message.id,
            fromUid = message.uid,
            conversationId = conversationId,
            messageType = message.type,
            content = message.content,
            time = message.time,
            status = SendStatus.SUCCESS.ordinal.toLong(),
            readStatus = ReadStatus.UNREAD.ordinal.toLong(),
        )
    }

    /** 批量把消息标记为已读。 */
    suspend fun updateMessageReadStatus(messageIdList: List<Long>) = withContext(dbDispatcher) {
        if (messageIdList.isEmpty()) return@withContext
        messageQueries.updateMessageReadStatus(
            readStatus = ReadStatus.READ.ordinal.toLong(),
            messageIds = messageIdList,
        )
    }

    /**
     * 保存一条发送中的消息。
     *
     * 先把 [CustomMessage.content] 用 [CustomMessage.encode] 序列化，
     * message_id 使用客户端消息 id [CustomMessage.cid]，会话 id 暂存接收方 [toUserId]。
     */
    suspend fun insertSendMessage(toUserId: String, message: CustomMessage) = withContext(dbDispatcher) {
        message.content = message.encode()
        messageQueries.insertMessage(
            messageId = message.cid,
            fromUid = message.uid,
            conversationId = toUserId,
            messageType = message.type,
            content = message.content,
            time = message.time,
            status = message.status.ordinal.toLong(),
            readStatus = ReadStatus.READ.ordinal.toLong(),
        )
    }

    /**
     * 更新发送中消息：服务端返回新的 message_id 后，用 [messageId] 替换客户端 id [cid]，
     * 同时写入真实会话 id 和发送状态。
     */
    suspend fun updateSendMessage(
        messageId: Long,
        conversationId: String,
        status: SendStatus,
        cid: Long,
    ) = withContext(dbDispatcher) {
        messageQueries.updateSendMessage(
            messageId = messageId,
            conversationId = conversationId,
            status = status.ordinal.toLong(),
            cid = cid,
        )
    }

    /** 查询某个会话的未读消息数。 */
    suspend fun getUnReadMessageCount(conversationId: String): Int = withContext(dbDispatcher) {
        messageQueries.selectUnreadMessageCount(
            conversationId = conversationId,
            readStatus = ReadStatus.UNREAD.ordinal.toLong(),
        ).executeAsOne().toInt()
    }

    /** 查询全部会话的未读消息总数。 */
    suspend fun getTotalUnReadMessageCount(): Int = withContext(dbDispatcher) {
        messageQueries.selectTotalUnreadMessageCount(
            readStatus = ReadStatus.UNREAD.ordinal.toLong(),
        ).executeAsOne().toInt()
    }

    /**
     * 查询会话消息，按 message_id 升序。
     *
     * [beginId] 大于 0 时只返回 message_id 小于 [beginId] 的消息（历史消息分页）。
     */
    suspend fun getCustomMessageList(conversationId: String, beginId: Long): List<CustomMessage> = withContext(dbDispatcher) {
        val rows = if (beginId > 0) {
            messageQueries.selectMessagesByConversationBefore(conversationId, beginId).executeAsList()
        } else {
            messageQueries.selectMessagesByConversation(conversationId).executeAsList()
        }
        rows.map { it.toCustomMessage() }
    }

    suspend fun getCustomMessageByMessageId(messageId: Long): CustomMessage? = withContext(dbDispatcher) {
        messageQueries.selectMessageByMessageId(messageId).executeAsOneOrNull()?.toCustomMessage()
    }

    private fun Tb_message.toCustomMessage(): CustomMessage {
        val messageType = message_type ?: ""
        val provider = MessageManager.getMessageProvider(messageType)
            ?: error("消息类型未注册: $messageType")
        val message = provider()
        message.id = message_id
        message.uid = from_uid ?: ""
        message.type = messageType
        message.conversationId = conversation_id ?: ""
        val rawContent = content ?: ""
        message.content = rawContent
        message.decode(rawContent)
        message.direction = if (message.uid == selfUid) Direction.SEND else Direction.RECEIVE
        message.time = time ?: 0L
        message.status = SendStatus.fromIndex((status ?: 0L).toInt()) ?: SendStatus.SENDING
        return message
    }
}
