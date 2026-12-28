package com.qinxue.zz.snow.kmp.app.network.api.auth

import com.qinxue.zz.snow.kmp.app.network.ApiClient
import com.qinxue.zz.snow.kmp.app.network.base.ApiError
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import com.qinxue.zz.snow.kmp.app.network.installSnowDefaults
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private const val TEST_BASE_URL = "https://api.example.com/api/"

private typealias MockHandler = suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData

private fun createApi(handler: MockHandler): AuthApi {
    val client = HttpClient(MockEngine) {
        installSnowDefaults(enableLogging = false)
        engine {
            addHandler(handler)
        }
    }
    return AuthApi(ApiClient(client, TEST_BASE_URL))
}

class AuthApiTest {
    @Test
    fun login_success_returns_login_data() {
        runTest {
            val api = createApi { request ->
                assertEquals(HttpMethod.Post, request.method)
                assertEquals("/api/auth/login", request.url.encodedPath)
                respond(
                    content =
                        """
                        {
                          "code": 10000,
                          "msg": "Success!",
                          "data": {
                            "appKey": "app-key",
                            "uid": "uid-1",
                            "token": "token-1"
                          }
                        }
                        """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }

            val result = api.login(username = "alice", password = "secret")

            val success = assertIs<ApiResult.Success<LoginData>>(result)
            assertEquals(LoginData(appKey = "app-key", uid = "uid-1", token = "token-1"), success.data)
        }
    }

    @Test
    fun login_business_error_is_mapped_to_business_error() {
        runTest {
            val api = createApi {
                respond(
                    content = """{"code":10104,"msg":"Username and Password not match."}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }

            val result = api.login(username = "alice", password = "wrong")

            val failure = assertIs<ApiResult.Failure>(result)
            val error = assertIs<ApiError.Business>(failure.error)
            assertEquals(10104, error.code)
            assertEquals("Username and Password not match.", error.msg)
        }
    }
}
