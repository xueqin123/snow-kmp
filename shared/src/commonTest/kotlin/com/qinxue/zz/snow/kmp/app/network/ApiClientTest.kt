package com.qinxue.zz.snow.kmp.app.network

import com.qinxue.zz.snow.kmp.app.network.base.ApiError
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private const val TEST_BASE_URL = "https://api.example.com/"

private typealias MockHandler = suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData

private fun createApi(handler: MockHandler): ApiClient {
    val client = HttpClient(MockEngine) {
        installSnowDefaults(enableLogging = false)
        engine {
            addHandler(handler)
        }
    }
    return ApiClient(client, TEST_BASE_URL)
}

@Serializable
private data class UserDto(val id: Long, val name: String)

class ApiClientTest {
    @Test
    fun get_parses_success_body() {
        runTest {
            val api = createApi { request ->
                assertEquals("/users/1", request.url.encodedPath)
                assertEquals("1", request.url.parameters["tenant"])
                respond(
                    content = """{"id":1,"name":"snow"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }

            val result = api.get<UserDto>("users/1", query = mapOf("tenant" to "1"))

            val success = assertIs<ApiResult.Success<UserDto>>(result)
            assertEquals(UserDto(1, "snow"), success.data)
        }
    }

    @Test
    fun http_error_is_mapped_with_status_and_body() {
        runTest {
            val api = createApi {
                respond(
                    content = """{"message":"未登录"}""",
                    status = HttpStatusCode.Unauthorized,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }

            val result = api.get<UserDto>("users/me")

            val failure = assertIs<ApiResult.Failure>(result)
            val error = assertIs<ApiError.Http>(failure.error)
            assertEquals(401, error.statusCode)
            assertEquals("""{"message":"未登录"}""", error.body)
        }
    }

    @Test
    fun invalid_json_is_mapped_to_serialization_error() {
        runTest {
            val api = createApi {
                respond(
                    content = "not-json",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
            }

            val result = api.get<UserDto>("users/1")

            val failure = assertIs<ApiResult.Failure>(result)
            assertIs<ApiError.Serialization>(failure.error)
        }
    }
}
