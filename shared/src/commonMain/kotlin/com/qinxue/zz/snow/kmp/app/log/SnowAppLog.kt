package com.qinxue.zz.snow.kmp.app.log

/**
 * 项目统一的日志门面，不依赖第三方日志库。
 *
 * Android 输出到 Logcat；iOS 输出到 stdout（println），可在 Xcode 控制台和 IntelliJ Run 窗口中查看。
 *
 * 用法示例：
 * ```
 * SnowAppLog.d("页面加载完成")
 * SnowAppLog.i("登录成功", tag = "Login")
 * SnowAppLog.e("登录失败", tag = "Login", throwable = e)
 * ```
 */
object SnowAppLog {
    const val DEFAULT_TAG: String = "SnowAPP"

    fun d(
        message: String,
        tag: String = DEFAULT_TAG,
        throwable: Throwable? = null,
    ) {
        platformLog(SnowLogLevel.Debug, tag, message, throwable)
    }

    fun i(
        message: String,
        tag: String = DEFAULT_TAG,
        throwable: Throwable? = null,
    ) {
        platformLog(SnowLogLevel.Info, tag, message, throwable)
    }

    fun w(
        message: String,
        tag: String = DEFAULT_TAG,
        throwable: Throwable? = null,
    ) {
        platformLog(SnowLogLevel.Warn, tag, message, throwable)
    }

    fun e(
        message: String,
        tag: String = DEFAULT_TAG,
        throwable: Throwable? = null,
    ) {
        platformLog(SnowLogLevel.Error, tag, message, throwable)
    }
}

internal enum class SnowLogLevel(val label: String) {
    Debug("D"),
    Info("I"),
    Warn("W"),
    Error("E"),
}

internal expect fun platformLog(
    level: SnowLogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
)
