package com.qinxue.zz.snow.kmp.imsdk.db.entity

import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationType

/**
 * 会话表实体，对应 Flutter 版本的 `Conversation`。
 *
 * [unReadCount] 不保存在会话表中，由消息表统计后回填（与 Flutter 版本一致）。
 */
data class Conversation(
    val conversationId: String = "",
    val type: ConversationType = ConversationType.SINGLE,
    val uidList: List<String> = emptyList(),
    val groupId: String = "",
    val readMsgId: Long = 0L,
    val lastId: Long = 0L,
    val lastUid: String = "",
    val lastType: String = "",
    val lastContent: String = "",
    val lastTime: Long = 0L,
    val time: Long = 0L,
    var unReadCount: Int = 0,
) {
    /** 数据库 uid_list 列的存储格式：逗号分隔。 */
    fun getUidListString(): String = uidList.joinToString(",")
}
