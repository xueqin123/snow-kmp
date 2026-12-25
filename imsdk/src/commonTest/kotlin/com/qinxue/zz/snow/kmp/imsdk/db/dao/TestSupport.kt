package com.qinxue.zz.snow.kmp.imsdk.db.dao

import app.cash.sqldelight.db.SqlDriver
import com.qinxue.zz.snow.kmp.imsdk.common.message.MessageContent
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.message.CustomMessage
import com.qinxue.zz.snow.kmp.imsdk.message.MessageManager

internal expect fun createTestDriver(): SqlDriver

internal fun createTestDatabase(): SnowDatabase = SnowDatabase(createTestDriver())

internal const val TEST_MESSAGE_TYPE: String = "TestMessage"

internal class TestMessage : CustomMessage() {
    var text: String = ""

    override fun encode(): String = text

    override fun decode(json: String) {
        text = json
    }
}

internal fun registerTestMessage() {
    MessageManager.registerMessageProvider(TEST_MESSAGE_TYPE) { TestMessage() }
}

internal fun testMessageContent(
    id: Long,
    uid: String = "other",
    type: String = TEST_MESSAGE_TYPE,
    content: String = "message-$id",
    time: Long = id * 1000,
): MessageContent = MessageContent(
    id = id,
    uid = uid,
    type = type,
    content = content,
    time = time,
)
