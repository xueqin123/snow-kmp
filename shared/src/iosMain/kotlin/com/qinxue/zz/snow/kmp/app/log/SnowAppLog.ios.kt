package com.qinxue.zz.snow.kmp.app.log

internal actual fun platformLog(
    level: SnowLogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    println("[${level.label}][$tag] $message")
    throwable?.let { println(it.stackTraceToString()) }
}
