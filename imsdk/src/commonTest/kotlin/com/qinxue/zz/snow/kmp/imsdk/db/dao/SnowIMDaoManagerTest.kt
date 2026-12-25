package com.qinxue.zz.snow.kmp.imsdk.db.dao

import app.cash.sqldelight.db.SqlDriver
import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext
import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationInfo
import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationType
import com.qinxue.zz.snow.kmp.imsdk.db.SnowIMDBHelper
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupDetail
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupEntity
import com.qinxue.zz.snow.kmp.imsdk.message.Direction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.CoroutineContext
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

internal class SnowIMDaoManagerTest {

    @BeforeTest
    fun setUp() {
        registerTestMessage()
    }

    @Test
    fun initRegistersAllDaosAndUsesSelfUid() = runTest {
        val daoManager = SnowIMDaoManager()
        daoManager.init(createTestDatabase(), "me", testDbDispatcher)

        val conversationDao = daoManager.getDao<SnowIMConversationDao>()
        val messageDao = daoManager.getDao<SnowIMMessageDao>()
        val groupDao = daoManager.getDao<SnowIMGroupDao>()
        assertNotNull(conversationDao)
        assertNotNull(messageDao)
        assertNotNull(groupDao)
        assertSame(conversationDao, daoManager.getDao(SnowIMConversationDao::class))

        conversationDao.saveConversationList(
            listOf(ConversationInfo(conversationId = "c1", type = ConversationType.SINGLE, uidList = listOf("me", "other"))),
        )
        assertEquals("c1", conversationDao.getConversationByConversationId("c1")?.conversationId)

        messageDao.saveReceiveSnowMessage("c1", testMessageContent(1, uid = "me"))
        messageDao.saveReceiveSnowMessage("c1", testMessageContent(2, uid = "other"))
        assertEquals(Direction.SEND, messageDao.getCustomMessageByMessageId(1)?.direction)
        assertEquals(Direction.RECEIVE, messageDao.getCustomMessageByMessageId(2)?.direction)

        groupDao.saveGroupEntity(
            GroupEntity(
                groupId = "g1",
                conversationId = "gc1",
                detail = GroupDetail(groupId = "g1", name = "群聊"),
            ),
        )
        assertEquals("群聊", groupDao.getGroupEntityByGroupId("g1")?.detail?.name)
    }

    @Test
    fun initByContextBuildsDatabaseNameFromAppidAndUid() = runTest {
        val createdNames = mutableListOf<String>()
        val context = object : SnowIMContext {
            override fun createDriver(databaseName: String): SqlDriver {
                createdNames += databaseName
                return createTestDriver()
            }
        }

        val daoManager = SnowIMDaoManager()
        daoManager.init(context, "appid", "me", testDbDispatcher)

        assertEquals(listOf("appid_me_im.db"), createdNames)
        daoManager.getDao<SnowIMMessageDao>().saveReceiveSnowMessage("c1", testMessageContent(1, uid = "me"))
        assertEquals(Direction.SEND, daoManager.getDao<SnowIMMessageDao>().getCustomMessageByMessageId(1)?.direction)
    }

    @Test
    fun databaseHelperReusesDatabaseForSameAppidAndUid() {
        var createCount = 0
        val context = object : SnowIMContext {
            override fun createDriver(databaseName: String): SqlDriver {
                createCount++
                return createTestDriver()
            }
        }
        val helper = SnowIMDBHelper(context)

        val first = helper.getDataBase("app", "u1")
        val second = helper.getDataBase("app", "u1")
        val otherUser = helper.getDataBase("app", "u2")

        assertSame(first, second)
        assertNotSame(first, otherUser)
        assertEquals(2, createCount)
    }

    @Test
    fun initByContextUsesContextDispatcherByDefault() = runTest {
        val dispatcher = CountingDispatcher()
        val context = object : SnowIMContext {
            override val dbDispatcher: CoroutineDispatcher = dispatcher

            override fun createDriver(databaseName: String): SqlDriver = createTestDriver()
        }

        val daoManager = SnowIMDaoManager()
        daoManager.init(context, "appid", "me")
        daoManager.getDao<SnowIMConversationDao>().getConversationAllList()

        assertTrue(dispatcher.dispatchCount > 0)
    }

    private class CountingDispatcher : CoroutineDispatcher() {
        var dispatchCount: Int = 0
            private set

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatchCount++
            block.run()
        }
    }
}
