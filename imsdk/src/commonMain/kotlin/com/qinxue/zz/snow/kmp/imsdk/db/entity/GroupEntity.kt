package com.qinxue.zz.snow.kmp.imsdk.db.entity

/**
 * 群组实体，对应 Flutter 版本的 `GroupEntity`。
 */
data class GroupEntity(
    val groupId: String = "",
    val conversationId: String = "",
    val detail: GroupDetail = GroupDetail(),
    val time: String = "",
)

/**
 * 群组详情，对应 Flutter 版本的 `GroupDetail`。
 */
data class GroupDetail(
    val groupId: String = "",
    val name: String = "",
    val portrait: String = "",
    val member: List<String> = emptyList(),
)
