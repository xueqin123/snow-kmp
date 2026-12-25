package com.qinxue.zz.snow.kmp.imsdk.message

import com.qinxue.zz.snow.kmp.imsdk.common.message.ConversationType

/**
 * 自定义消息基类，对应 Flutter 版本的 `CustomMessage`。
 *
 * 子类通过 [encode] / [decode] 负责消息正文的序列化，数据库只保存序列化后的字符串。
 */
abstract class CustomMessage {
    var id: Long = 0
    var uid: String = ""
    var cid: Long = 0
    var type: String = ""
    var targetId: String = ""
    var conversationId: String = ""
    var conversationType: ConversationType = ConversationType.SINGLE
    var time: Long = 0
    var direction: Direction = Direction.SEND
    var status: SendStatus = SendStatus.SENDING
    var content: String = ""

    /** 把当前消息序列化为数据库表中保存的 content 字符串。 */
    abstract fun encode(): String

    /** 把数据库表中保存的 content 字符串还原到当前消息。 */
    abstract fun decode(json: String)
}

enum class Direction { SEND, RECEIVE }
