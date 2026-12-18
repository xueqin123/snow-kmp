package com.qinxue.zz.snow.kmp.app.network

import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * 基于 Ktor 的共享网络客户端。
 *
 * 用法：
 * ```
 * @Serializable
 * data class UserDto(val id: Long, val name: String)
 *
 * when (val result = SnowApi.get<UserDto>("v1/users/me")) {
 *     is ApiResult.Success -> print(result.data.name)
 *     is ApiResult.Failure -> print(result.error)
 * }
 * ```
 *
 * 鉴权头可以通过请求的 [headers] 传入；如果需要 token 刷新等能力，可使用
 * [SnowHttpClient.createHttpClient] 安装 Ktor Auth 插件后自行构造 [ApiClient]。
 */
open class ApiClient(
    val httpClient: HttpClient,
    baseUrl: String,
) {
    @PublishedApi
    internal val baseUrl: String = baseUrl.trimEnd('/')

    suspend inline fun <reified T> get(
        path: String,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): ApiResult<T> = safeApiCall {
        httpClient.get(resolveUrl(path)) {
            headers.forEach { (name, value) -> header(name, value) }
            query.forEach { (name, value) -> parameter(name, value) }
        }
    }

    suspend inline fun <reified Req, reified Res> post(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.post(resolveUrl(path)) {
            headers.forEach { (name, value) -> header(name, value) }
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified Req, reified Res> put(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.put(resolveUrl(path)) {
            headers.forEach { (name, value) -> header(name, value) }
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified Req, reified Res> patch(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.patch(resolveUrl(path)) {
            headers.forEach { (name, value) -> header(name, value) }
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified T> delete(
        path: String,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
    ): ApiResult<T> = safeApiCall {
        httpClient.delete(resolveUrl(path)) {
            headers.forEach { (name, value) -> header(name, value) }
            query.forEach { (name, value) -> parameter(name, value) }
        }
    }

    @PublishedApi
    internal fun resolveUrl(path: String): String {
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val normalized = path.trimStart('/')
        return if (normalized.isEmpty()) "$baseUrl/" else "$baseUrl/$normalized"
    }
}

/** 使用全局 HttpClient 与 [NetworkConfig.BASE_URL] 的默认客户端。 */
object SnowApi : ApiClient(SnowHttpClient.instance, NetworkConfig.BASE_URL)

@PublishedApi
internal const val MAX_ERROR_BODY_LENGTH: Int = 1000

/**
 * 执行请求并把 Ktor 异常转换成 [ApiResult.Failure]。
 * 协程取消（[CancellationException]）会继续向上抛出，不会被当作业务失败吞掉。
 */
@PublishedApi
internal suspend inline fun <reified T> safeApiCall(
    crossinline request: suspend () -> HttpResponse,
): ApiResult<T> = try {
    val response = request()
    val data: T = if (T::class == Unit::class) {
        Unit as T
    } else {
        response.body<T>()
    }
    ApiResult.Success(data)
} catch (e: CancellationException) {
    throw e
} catch (e: ResponseException) {
    val errorBody = try {
        e.response.bodyAsText()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Throwable) {
        null
    }
    ApiResult.Failure(
        ApiError.Http(
            statusCode = e.response.status.value,
            statusDescription = e.response.status.description,
            body = errorBody?.take(MAX_ERROR_BODY_LENGTH),
        ),
    )
} catch (e: HttpRequestTimeoutException) {
    ApiResult.Failure(ApiError.Timeout(e))
} catch (e: ConnectTimeoutException) {
    ApiResult.Failure(ApiError.Timeout(e))
} catch (e: SocketTimeoutException) {
    ApiResult.Failure(ApiError.Timeout(e))
} catch (e: ContentConvertException) {
    ApiResult.Failure(ApiError.Serialization(e))
} catch (e: SerializationException) {
    ApiResult.Failure(ApiError.Serialization(e))
} catch (e: NoTransformationFoundException) {
    ApiResult.Failure(ApiError.Serialization(e))
} catch (e: IOException) {
    ApiResult.Failure(ApiError.Network(e))
} catch (e: Exception) {
    ApiResult.Failure(ApiError.Unknown(e))
}
