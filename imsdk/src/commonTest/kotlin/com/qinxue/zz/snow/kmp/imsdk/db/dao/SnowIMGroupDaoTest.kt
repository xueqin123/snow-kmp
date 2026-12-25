package com.qinxue.zz.snow.kmp.imsdk.db.dao

import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupDetail
import com.qinxue.zz.snow.kmp.imsdk.db.entity.GroupEntity
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class SnowIMGroupDaoTest {

    @Test
    fun saveAndQueryGroup() = runTest {
        val dao = SnowIMGroupDao(createTestDatabase(), testDbDispatcher)
        dao.saveGroupEntity(
            GroupEntity(
                groupId = "g1",
                conversationId = "c1",
                detail = GroupDetail(
                    groupId = "g1",
                    name = "群聊",
                    portrait = "https://example.com/g1.png",
                ),
                time = "2026-12-25 10:00:00",
            ),
        )

        val group = dao.getGroupEntityByGroupId("g1")!!
        assertEquals("g1", group.groupId)
        assertEquals("c1", group.conversationId)
        assertEquals("g1", group.detail.groupId)
        assertEquals("群聊", group.detail.name)
        assertEquals("https://example.com/g1.png", group.detail.portrait)
        assertEquals(emptyList(), group.detail.member)
        assertEquals("2026-12-25 10:00:00", group.time)

        assertEquals(group, dao.getGroupDetailByConversationId("c1"))

        assertNull(dao.getGroupEntityByGroupId("missing"))
        assertNull(dao.getGroupDetailByConversationId("missing"))
    }

    @Test
    fun saveGroupEntityReplacesExistingGroup() = runTest {
        val dao = SnowIMGroupDao(createTestDatabase(), testDbDispatcher)
        dao.saveGroupEntity(
            GroupEntity(
                groupId = "g1",
                conversationId = "c1",
                detail = GroupDetail(groupId = "g1", name = "old", portrait = "old-url"),
                time = "100",
            ),
        )
        dao.saveGroupEntity(
            GroupEntity(
                groupId = "g1",
                conversationId = "c2",
                detail = GroupDetail(groupId = "g1", name = "new", portrait = "new-url"),
                time = "200",
            ),
        )

        assertNull(dao.getGroupDetailByConversationId("c1"))
        val group = dao.getGroupDetailByConversationId("c2")!!
        assertEquals("new", group.detail.name)
        assertEquals("new-url", group.detail.portrait)
        assertEquals("200", group.time)
    }
}
