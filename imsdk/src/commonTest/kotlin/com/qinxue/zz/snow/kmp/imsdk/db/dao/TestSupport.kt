package com.qinxue.zz.snow.kmp.imsdk.db.dao

import app.cash.sqldelight.db.SqlDriver
import com.qinxue.zz.snow.kmp.imsdk.common.message.MessageContent
import com.qinxue.zz.snow.kmp.imsdk.db.SnowDatabase
import com.qinxue.zz.snow.kmp.imsdk.message.CustomMessage
import com.qinxue.zz.snow.kmp.imsdk.message.MessageManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal expect fun createTestDriver(): SqlDriver

internal fun createTestDatabase(): SnowDatabase = SnowDatabase(createTestDriver())

/** 测试中注入的调度器：立即在当前线程执行，避免测试切到真实线程池。 */
internal val testDbDispatcher: CoroutineDispatcher = Dispatchers.Unconfined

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
