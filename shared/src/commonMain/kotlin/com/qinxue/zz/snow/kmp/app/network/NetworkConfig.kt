package com.qinxue.zz.snow.kmp.app.network

/**
 * 网络层配置。
 *
 * 接入真实环境时，把 [BASE_URL] 改成后端地址；Release 构建请将 [HTTP_LOGGING_ENABLED] 设为 false，
 * 避免请求地址等调试信息进入日志。
 */
object NetworkConfig {
    /** 后端基础地址，建议以 `/` 结尾。 */
    const val BASE_URL: String = "https://www.qinzimo.cn/api/"
    const val DEV_URL: String = "http://xx.xx.xx.xx:8080/api/"
    /** 是否输出 Ktor 请求日志（走 [com.qinxue.zz.snow.kmp.app.log.SnowAppLog]）。 */
    const val HTTP_LOGGING_ENABLED: Boolean = true

    const val REQUEST_TIMEOUT_MS: Long = 20_000L
    const val CONNECT_TIMEOUT_MS: Long = 10_000L
    const val SOCKET_TIMEOUT_MS: Long = 20_000L
}
