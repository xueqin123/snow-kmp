package com.qinxue.zz.snow.kmp.imsdk.message

/**
 * 消息发送状态，声明顺序与数据库 status 字段保存的值一致（ordinal）。
 */
enum class SendStatus {
    SENDING,
    PERSIST,
    SUCCESS,
    FAILED,
    ;

    companion object {
        fun fromIndex(index: Int): SendStatus? = entries.getOrNull(index)
    }
}

/**
 * 消息已读状态，声明顺序与数据库 read_status 字段保存的值一致（ordinal）。
 */
enum class ReadStatus {
    READ,
    UNREAD,
    ;

    companion object {
        fun fromIndex(index: Int): ReadStatus? = entries.getOrNull(index)
    }
}
