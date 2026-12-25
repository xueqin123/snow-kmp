package com.qinxue.zz.snow.kmp.imsdk.message

/**
 * 消息类型注册表，对应 Flutter 版本的 `MessageManager`。
 *
 * 从数据库读取消息时，会按 message_type 找到注册的 Provider 创建对应的 [CustomMessage]。
 */
object MessageManager {
    private val messageProviders = mutableMapOf<String, () -> CustomMessage>()

    fun registerMessageProvider(type: String, provider: () -> CustomMessage) {
        messageProviders[type] = provider
    }

    fun getMessageProvider(type: String): (() -> CustomMessage)? = messageProviders[type]
}
