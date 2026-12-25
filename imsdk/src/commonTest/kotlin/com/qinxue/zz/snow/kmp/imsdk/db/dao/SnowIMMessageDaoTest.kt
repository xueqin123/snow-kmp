package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.message.Direction
import com.qinxue.zz.snow.kmp.imsdk.message.ReadStatus
import com.qinxue.zz.snow.kmp.imsdk.message.SendStatus
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class SnowIMMessageDaoTest {

    @BeforeTest
    fun setUp() {
        registerTestMessage()
    }

    @Test
    fun saveSnowMessageListMarksLatestMessagesUnread() {
        val database = createTestDatabase()
        val dao = SnowIMMessageDao(database, "me")
        // 故意乱序传入，DAO 内部按 id 倒序后再计算未读
        dao.saveSnowMessageList(
            "c1",
            listOf(testMessageContent(1), testMessageContent(3), testMessageContent(2)),
            unReadCount = 2,
        )

        val messages = dao.getCustomMessageList("c1", 0)
        assertEquals(listOf(1L, 2L, 3L), messages.map { it.id })
        assertEquals(listOf("message-1", "message-2", "message-3"), messages.map { (it as TestMessage).text })
        assertTrue(messages.all { it.status == SendStatus.SUCCESS })
        assertTrue(messages.all { it.uid == "other" })
        assertTrue(messages.all { it.type == TEST_MESSAGE_TYPE })
        assertTrue(messages.all { it.conversationId == "c1" })
        assertEquals(listOf(1_000L, 2_000L, 3_000L), messages.map { it.time })

        // 倒序后的前两条（3、2）未读，其余已读
        assertEquals(ReadStatus.UNREAD.ordinal.toLong(), database.readStatus(2))
        assertEquals(ReadStatus.UNREAD.ordinal.toLong(), database.readStatus(3))
        assertEquals(ReadStatus.READ.ordinal.toLong(), database.readStatus(1))
        assertEquals(2, dao.getUnReadMessageCount("c1"))
    }

    @Test
    fun saveSnowMessageListIgnoresExistingMessageId() {
        val dao = SnowIMMessageDao(createTestDatabase())
        dao.saveSnowMessageList("c1", listOf(testMessageContent(1, content = "first")), 0)
        dao.saveSnowMessageList("c1", listOf(testMessageContent(1, content = "second")), 0)

        assertEquals(1, dao.getCustomMessageList("c1", 0).size)
        assertEquals("first", (dao.getCustomMessageByMessageId(1) as TestMessage).text)
    }

    @Test
    fun saveReceiveSnowMessageReplacesAndMarksUnread() {
        val database = createTestDatabase()
        val dao = SnowIMMessageDao(database, "me")
        dao.saveSnowMessageList("c1", listOf(testMessageContent(5, content = "history", uid = "me")), 0)

        dao.saveReceiveSnowMessage("c1", testMessageContent(5, content = "receive"))

        val message = dao.getCustomMessageByMessageId(5) as TestMessage
        assertEquals("receive", message.text)
        assertEquals("other", message.uid)
        assertEquals(Direction.RECEIVE, message.direction)
        assertEquals(ReadStatus.UNREAD.ordinal.toLong(), database.readStatus(5))
        assertEquals(1, dao.getCustomMessageList("c1", 0).size)
    }

    @Test
    fun updateMessageReadStatusMarksOnlyGivenMessagesRead() {
        val database = createTestDatabase()
        val dao = SnowIMMessageDao(database)
        dao.saveSnowMessageList(
            "c1",
            listOf(testMessageContent(1), testMessageContent(2), testMessageContent(3)),
            unReadCount = 3,
        )
        assertEquals(3, dao.getUnReadMessageCount("c1"))

        dao.updateMessageReadStatus(listOf(1, 3))

        assertEquals(1, dao.getUnReadMessageCount("c1"))
        assertEquals(ReadStatus.READ.ordinal.toLong(), database.readStatus(1))
        assertEquals(ReadStatus.UNREAD.ordinal.toLong(), database.readStatus(2))
        assertEquals(ReadStatus.READ.ordinal.toLong(), database.readStatus(3))

        // 空列表直接返回，不影响已有未读状态
        dao.updateMessageReadStatus(emptyList())
        assertEquals(1, dao.getUnReadMessageCount("c1"))
    }

    @Test
    fun unreadCountsAreScopedByConversation() {
        val dao = SnowIMMessageDao(createTestDatabase())
        dao.saveReceiveSnowMessage("c1", testMessageContent(1))
        dao.saveReceiveSnowMessage("c1", testMessageContent(2))
        dao.saveReceiveSnowMessage("c2", testMessageContent(3))
        dao.saveSnowMessageList("c2", listOf(testMessageContent(4)), 0)

        assertEquals(2, dao.getUnReadMessageCount("c1"))
        assertEquals(1, dao.getUnReadMessageCount("c2"))
        assertEquals(0, dao.getUnReadMessageCount("c3"))
        assertEquals(3, dao.getTotalUnReadMessageCount())
    }

    @Test
    fun getCustomMessageListFiltersByBeginIdAndOrdersAscending() {
        val dao = SnowIMMessageDao(createTestDatabase())
        dao.saveSnowMessageList(
            "c1",
            listOf(testMessageContent(1), testMessageContent(2), testMessageContent(3), testMessageContent(4)),
            0,
        )
        dao.saveSnowMessageList("c2", listOf(testMessageContent(5)), 0)

        assertEquals(listOf(1L, 2L, 3L, 4L), dao.getCustomMessageList("c1", 0).map { it.id })
        assertEquals(listOf(1L, 2L), dao.getCustomMessageList("c1", 3).map { it.id })
        assertEquals(emptyList(), dao.getCustomMessageList("c1", 1).map { it.id })
        assertEquals(listOf(5L), dao.getCustomMessageList("c2", 0).map { it.id })
    }

    @Test
    fun insertSendMessageEncodesContentAndUsesClientId() {
        val database = createTestDatabase()
        val dao = SnowIMMessageDao(database, "me")
        val sending = TestMessage().apply {
            uid = "me"
            cid = 700
            type = TEST_MESSAGE_TYPE
            targetId = "u1"
            time = 1_234
            text = "hello"
            status = SendStatus.SENDING
        }

        dao.insertSendMessage("u1", sending)

        assertEquals("hello", sending.content)
        val stored = dao.getCustomMessageByMessageId(700) as TestMessage
        assertEquals("hello", stored.text)
        assertEquals("me", stored.uid)
        assertEquals("u1", stored.conversationId)
        assertEquals(1_234L, stored.time)
        assertEquals(SendStatus.SENDING, stored.status)
        assertEquals(Direction.SEND, stored.direction)
        assertEquals(TEST_MESSAGE_TYPE, stored.type)
        assertEquals(ReadStatus.READ.ordinal.toLong(), database.readStatus(700))
    }

    @Test
    fun updateSendMessageReplacesClientIdWithServerId() {
        val dao = SnowIMMessageDao(createTestDatabase(), "me")
        val sending = TestMessage().apply {
            uid = "me"
            cid = 700
            type = TEST_MESSAGE_TYPE
            text = "hello"
            status = SendStatus.SENDING
        }
        dao.insertSendMessage("u1", sending)

        dao.updateSendMessage(
            messageId = 800,
            conversationId = "c1",
            status = SendStatus.SUCCESS,
            cid = 700,
        )

        assertNull(dao.getCustomMessageByMessageId(700))
        val updated = dao.getCustomMessageByMessageId(800) as TestMessage
        assertEquals("c1", updated.conversationId)
        assertEquals(SendStatus.SUCCESS, updated.status)
        assertEquals("hello", updated.text)
    }

    @Test
    fun getCustomMessageByMessageIdReturnsNullWhenMissing() {
        val dao = SnowIMMessageDao(createTestDatabase())
        assertNull(dao.getCustomMessageByMessageId(404))
    }

    @Test
    fun getCustomMessageByMessageIdFailsWhenMessageTypeIsNotRegistered() {
        val dao = SnowIMMessageDao(createTestDatabase())
        dao.saveReceiveSnowMessage("c1", testMessageContent(1, type = "NotRegistered"))

        assertFailsWith<IllegalStateException> {
            dao.getCustomMessageByMessageId(1)
        }
    }

    @Test
    fun directionIsComputedFromSelfUid() {
        val dao = SnowIMMessageDao(createTestDatabase(), "me")
        dao.saveReceiveSnowMessage("c1", testMessageContent(1, uid = "me"))
        dao.saveReceiveSnowMessage("c1", testMessageContent(2, uid = "other"))

        assertEquals(Direction.SEND, dao.getCustomMessageByMessageId(1)?.direction)
        assertEquals(Direction.RECEIVE, dao.getCustomMessageByMessageId(2)?.direction)
    }

    private fun SnowDatabase.readStatus(messageId: Long): Long? =
        messageQueries.selectMessageByMessageId(messageId).executeAsOne().read_status
}
