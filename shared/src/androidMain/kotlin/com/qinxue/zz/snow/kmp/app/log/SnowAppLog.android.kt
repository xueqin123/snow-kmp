package com.qinxue.zz.snow.kmp.app.log

import android.util.Log

internal actual fun platformLog(
    level: SnowLogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    when (level) {
        SnowLogLevel.Debug -> Log.d(tag, message, throwable)
        SnowLogLevel.Info -> Log.i(tag, message, throwable)
        SnowLogLevel.Warn -> Log.w(tag, message, throwable)
        SnowLogLevel.Error -> Log.e(tag, message, throwable)
    }
}
