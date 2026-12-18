package com.qinxue.zz.snow.kmp.app.network

import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * 共享 HttpClient 的创建入口。
 *
 * 引擎由平台依赖自动选择：Android 使用 OkHttp，iOS 使用 Darwin（NSURLSession）。
 * 需要安装额外插件（例如鉴权）时，使用 [createHttpClient] 传入配置，再构造自己的 [ApiClient]：
 * ```
 * val client = SnowHttpClient.createHttpClient {
 *     install(Auth) { ... }
 * }
 * val api = ApiClient(client, NetworkConfig.BASE_URL)
 * ```
 */
object SnowHttpClient {
    /** 全局共享实例，供 [SnowApi] 使用。 */
    val instance: HttpClient by lazy { createHttpClient() }

    fun createHttpClient(
        configure: HttpClientConfig<*>.() -> Unit = {},
    ): HttpClient = HttpClient {
        installSnowDefaults()
        configure()
    }
}

/**
 * 给 HttpClient 安装项目的默认插件：JSON 序列化、超时、日志（可通过 [NetworkConfig] 关闭）。
 * 抽成扩展函数便于测试里用 MockEngine 创建同样配置的客户端。
 */
internal fun HttpClientConfig<*>.installSnowDefaults(
    enableLogging: Boolean = NetworkConfig.HTTP_LOGGING_ENABLED,
) {
    expectSuccess = true

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
                explicitNulls = false
            },
        )
    }

    install(HttpTimeout) {
        requestTimeoutMillis = NetworkConfig.REQUEST_TIMEOUT_MS
        connectTimeoutMillis = NetworkConfig.CONNECT_TIMEOUT_MS
        socketTimeoutMillis = NetworkConfig.SOCKET_TIMEOUT_MS
    }

    // 保存登录后服务端下发的 SESSIONID，后续受 Shiro 保护的接口需要携带它。
    install(HttpCookies)

    if (enableLogging) {
        install(Logging) {
            level = LogLevel.INFO
            logger = SnowKtorLogger
            sanitizeHeader { header ->
                header.equals(HttpHeaders.Authorization, ignoreCase = true) ||
                    header.equals(HttpHeaders.Cookie, ignoreCase = true)
            }
        }
    }
}

private object SnowKtorLogger : Logger {
    override fun log(message: String) {
        SnowAppLog.d(message, tag = "HTTP")
    }
}
