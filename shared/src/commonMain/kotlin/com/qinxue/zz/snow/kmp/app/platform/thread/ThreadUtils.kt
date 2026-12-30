package com.qinxue.zz.snow.kmp.app.platform.thread

/**
 * 当前线程信息。
 *
 * [id] 在 Android 上是 Thread.id，在 iOS 上是 Mach thread id，统一转成字符串方便打印。
 */
data class ThreadInfo(
    val name: String,
    val id: String,
    val isMainThread: Boolean,
) {
    override fun toString(): String = "Thread(name=$name, id=$id, main=$isMainThread)"
}

object ThreadUtils {
    /**
     * 获取当前线程的 name、id 以及是否为主线程。
     */
    fun currentThreadInfo(): ThreadInfo = platformCurrentThreadInfo()

    /**
     * 当前是否运行在主线程。
     */
    fun isMainThread(): Boolean = platformIsMainThread()
}

internal expect fun platformCurrentThreadInfo(): ThreadInfo

internal expect fun platformIsMainThread(): Boolean
