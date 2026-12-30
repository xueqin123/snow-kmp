package com.qinxue.zz.snow.kmp.app.network

import com.qinxue.zz.snow.kmp.app.log.SnowAppLog
import com.qinxue.zz.snow.kmp.app.network.base.SnowResult
import com.qinxue.zz.snow.kmp.app.network.env.Env
import com.qinxue.zz.snow.kmp.app.screen.debug.sp.EnvSp
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.cookies.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.CancellationException


/**
 * 网络请求
 */
object ApiClient {
    const val URL_RELEASE: String = "https://www.qinzimo.cn/api"
    const val URL_DEV: String = "http://192.168.50.85:8010/api"
    private var baseUrl: String = ""
        get() {
            if (field.isEmpty()) {
                when (EnvSp.env) {
                    Env.RELEASE.value -> {
                        field = URL_RELEASE
                    }

                    Env.DEV.value -> {
                        field = URL_DEV
                    }
                }
            }
            return field
        }

    val httpClient: HttpClient = HttpClient {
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
    }

    suspend inline fun <reified Res> get(
        path: String,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): SnowResult<Res> {
        val response = httpClient.get(resolvePath(path)) {
            query.forEach { (name, value) -> parameter(name, value) }
            headers.forEach { (name, value) -> header(name, value) }
        }
        return createResult<Res>(response)
    }

    suspend inline fun <reified Req, reified Res> post(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): SnowResult<Res> {
        val response = httpClient.post(resolvePath(path)) {
            query.forEach { (name, value) -> parameter(name, value) }
            headers.forEach { (name, value) -> header(name, value) }
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        return createResult<Res>(response)
    }

    suspend inline fun <reified Req, reified Res> put(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): SnowResult<Res> {
        return execute {
            httpClient.put(resolvePath(path)) {
                query.forEach { (name, value) -> parameter(name, value) }
                headers.forEach { (name, value) -> header(name, value) }
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
    }

    suspend inline fun <reified Req, reified Res> patch(
        path: String,
        body: Req,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): SnowResult<Res> {
        return execute {
            httpClient.patch(resolvePath(path)) {
                query.forEach { (name, value) -> parameter(name, value) }
                headers.forEach { (name, value) -> header(name, value) }
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }
    }

    suspend inline fun <reified Req, reified Res> delete(
        path: String,
        query: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): SnowResult<Res> {
        return execute {
            httpClient.delete(resolvePath(path)) {
                query.forEach { (name, value) -> parameter(name, value) }
                headers.forEach { (name, value) -> header(name, value) }
            }
        }
    }

    fun resolvePath(path: String): String {
        return "${baseUrl}/$path"
    }

    suspend inline fun <reified Res> execute(
        request: suspend () -> HttpResponse,
    ): SnowResult<Res> {
        try {
            return createResult<Res>(request())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            return SnowResult(-1, e.message)
        }
    }


    suspend inline fun <reified T> createResult(httpResponse: HttpResponse): SnowResult<T> {
        return if (httpResponse.status == HttpStatusCode.OK) {
            httpResponse.body<SnowResult<T>>()
        } else {
            SnowResult<T>(httpResponse.status.value, httpResponse.status.description, null)
        }
    }
}
