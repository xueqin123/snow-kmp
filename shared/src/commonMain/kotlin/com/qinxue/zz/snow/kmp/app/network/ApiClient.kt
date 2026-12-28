package com.qinxue.zz.snow.kmp.app.network

import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.network.base.ApiError
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.network.sockets.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

object SnowApi : ApiClient(HttpClient {
    expectSuccess = true
    install(ContentNegotiation) { json() }
    install(HttpCookies)
    install(Logging) {
        level = LogLevel.ALL
        logger = object : Logger {
            override fun log(message: String) {
                SnowAppLog.d(message, tag = "HTTP")
            }
        }
    }
})

/**
 * 网络请求
 */
open class ApiClient(
    val httpClient: HttpClient
) {
    val baseUrl: String = "https://www.qinzimo.cn/api/"

    suspend inline fun <reified T> get(
        path: String,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<T> = safeApiCall {
        httpClient.get("$baseUrl/$path") {
            query.forEach { (name, value) -> parameter(name, value) }
        }
    }

    suspend inline fun <reified Req, reified Res> post(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.post("$baseUrl/$path") {
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified Req, reified Res> put(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.put("$baseUrl/$path") {
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified Req, reified Res> patch(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<Res> = safeApiCall {
        httpClient.patch("$baseUrl/$path") {
            query.forEach { (name, value) -> parameter(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified T> delete(
        path: String,
        query: Map<String, String> = emptyMap(),
    ): ApiResult<T> = safeApiCall {
        httpClient.delete("$baseUrl/$path") {
            query.forEach { (name, value) -> parameter(name, value) }
        }
    }
}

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
            body = errorBody?.take(1000),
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
