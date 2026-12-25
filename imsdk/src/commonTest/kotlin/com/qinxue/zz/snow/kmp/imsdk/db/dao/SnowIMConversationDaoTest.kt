package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationInfo
import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationType
import com.qinxue.zz.snow.kmp.imsdk.common.message.MessageContent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class SnowIMConversationDaoTest {

    @Test
    fun saveAndQueryConversations() = runTest {
        val dao = SnowIMConversationDao(createTestDatabase(), testDbDispatcher)
        dao.saveConversationList(
            listOf(
                ConversationInfo(
                    conversationId = "c1",
                    type = ConversationType.SINGLE,
                    uidList = listOf("me", "u1"),
                    readMsgId = 11,
                    lastContent = MessageContent(
                        id = 101,
                        uid = "u1",
                        type = "TestMessage",
                        content = "hi",
                        time = 1_000,
                    ),
                    time = 99,
                ),
                ConversationInfo(
                    conversationId = "c2",
                    type = ConversationType.GROUP,
                    uidList = listOf("me", "u2", "u3"),
                    groupId = "g1",
                    readMsgId = 22,
                    lastContent = MessageContent(
                        id = 202,
                        uid = "u3",
                        type = "TestMessage",
                        content = "group",
                        time = 2_000,
                    ),
                    time = 20,
                ),
            ),
        )

        // 按 last_time 倒序
        val all = dao.getConversationAllList()
        assertEquals(listOf("c2", "c1"), all.map { it.conversationId })

        val conversation = all[1]
        assertEquals(ConversationType.SINGLE, conversation.type)
        assertEquals(listOf("me", "u1"), conversation.uidList)
        assertEquals("me,u1", conversation.getUidListString())
        assertEquals(11L, conversation.readMsgId)
        assertEquals(101L, conversation.lastId)
        assertEquals("u1", conversation.lastUid)
        assertEquals("TestMessage", conversation.lastType)
        assertEquals("hi", conversation.lastContent)
        assertEquals(1_000L, conversation.lastTime)
        assertEquals(99L, conversation.time)

        assertEquals("c1", dao.getConversationByConversationId("c1")?.conversationId)
        assertNull(dao.getConversationByConversationId("missing"))
    }

    @Test
    fun querySingleConversationByTargetOnlyMatchesSingleConversation() = runTest {
        val dao = SnowIMConversationDao(createTestDatabase(), testDbDispatcher)
        dao.saveConversationList(
            listOf(
                ConversationInfo(
                    conversationId = "single",
                    type = ConversationType.SINGLE,
                    uidList = listOf("me", "u1"),
                ),
                ConversationInfo(
                    conversationId = "group",
                    type = ConversationType.GROUP,
                    uidList = listOf("me", "u1", "u3"),
                    groupId = "g1",
                ),
            ),
        )

        assertEquals("single", dao.getSingleConversationByTarget("u1")?.conversationId)
        assertNull(dao.getSingleConversationByTarget("u3"))
        assertNull(dao.getSingleConversationByTarget("not-exist"))
    }

    @Test
    fun saveConversationListReplacesExistingConversation() = runTest {
        val dao = SnowIMConversationDao(createTestDatabase(), testDbDispatcher)
        dao.saveConversationList(
            listOf(
                ConversationInfo(
                    conversationId = "c1",
                    type = ConversationType.SINGLE,
                    uidList = listOf("me", "u1"),
                    readMsgId = 1,
                    lastContent = MessageContent(id = 10, uid = "u1", content = "old", time = 100),
                ),
            ),
        )
        dao.saveConversationList(
            listOf(
                ConversationInfo(
                    conversationId = "c1",
                    type = ConversationType.SINGLE,
                    uidList = listOf("me", "u1"),
                    readMsgId = 2,
                    lastContent = MessageContent(id = 20, uid = "me", content = "new", time = 200),
                ),
            ),
        )

        val all = dao.getConversationAllList()
        assertEquals(1, all.size)
        assertEquals(2L, all.first().readMsgId)
        assertEquals(20L, all.first().lastId)
        assertEquals("new", all.first().lastContent)
    }

    @Test
    fun saveConversationWithoutLastContentUsesDefaults() = runTest {
        val dao = SnowIMConversationDao(createTestDatabase(), testDbDispatcher)
        dao.saveConversationList(
            listOf(
                ConversationInfo(
                    conversationId = "c1",
                    type = ConversationType.GROUP,
                    uidList = emptyList(),
                    groupId = "g1",
                    time = 30,
                ),
            ),
        )

        val conversation = dao.getConversationByConversationId("c1")!!
        assertEquals(ConversationType.GROUP, conversation.type)
        assertEquals(emptyList(), conversation.uidList)
        assertEquals("", conversation.getUidListString())
        assertEquals("g1", conversation.groupId)
        assertEquals(0L, conversation.lastId)
        assertEquals("", conversation.lastUid)
        assertEquals("", conversation.lastType)
        assertEquals("", conversation.lastContent)
        assertEquals(0L, conversation.lastTime)
        assertEquals(30L, conversation.time)
    }
}
