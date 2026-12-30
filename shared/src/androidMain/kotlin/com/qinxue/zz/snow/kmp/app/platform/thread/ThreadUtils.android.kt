package com.qinxue.zz.snow.kmp.app.platform.thread

import android.os.Looper

internal actual fun platformCurrentThreadInfo(): ThreadInfo {
    val thread = Thread.currentThread()
    return ThreadInfo(
        name = thread.name,
        id = thread.id.toString(),
        isMainThread = platformIsMainThread(),
    )
}

internal actual fun platformIsMainThread(): Boolean {
    return Looper.myLooper() == Looper.getMainLooper()
}
