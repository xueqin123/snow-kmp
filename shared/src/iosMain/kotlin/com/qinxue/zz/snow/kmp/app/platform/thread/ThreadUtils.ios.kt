package com.qinxue.zz.snow.kmp.app.platform.thread

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSThread
import platform.posix.pthread_mach_thread_np
import platform.posix.pthread_self

@OptIn(ExperimentalForeignApi::class)
internal actual fun platformCurrentThreadInfo(): ThreadInfo {
    val id = pthread_mach_thread_np(pthread_self())
    val name = NSThread.currentThread.name?.takeIf { it.isNotBlank() } ?: "thread-$id"
    return ThreadInfo(
        name = name,
        id = id.toString(),
        isMainThread = platformIsMainThread(),
    )
}

internal actual fun platformIsMainThread(): Boolean = NSThread.isMainThread
