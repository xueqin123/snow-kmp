package com.qinxue.zz.snow.kmp.app.network.api.auth

import com.qinxue.zz.snow.kmp.app.network.ApiClient
import com.qinxue.zz.snow.kmp.app.network.base.ApiEnvelope
import com.qinxue.zz.snow.kmp.app.network.base.ApiResult
import com.qinxue.zz.snow.kmp.app.network.SnowApi
import com.qinxue.zz.snow.kmp.app.network.base.toApiResult
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginData(
    val appKey: String,
    val uid: String,
    val token: String,
)

/**
 * 登录相关接口。
 *
 * 服务端路径为 `/api/auth/login`，`NetworkConfig.BASE_URL` 已包含 `/api/`，因此这里使用 `auth/login`。
 * 服务端业务失败时 HTTP 状态码仍为 200，最终结果会以 [com.qinxue.zz.snow.kmp.app.network.base.ApiError.Business]
 * 返回。
 */
open class AuthApi(private val apiClient: ApiClient = SnowApi, ) {
    /**
     * 登录。
     *
     * @param username 服务端字段名，对应客户端登录页里的“账号”
     * @param password 明文密码，由服务端 Shiro 加盐校验，客户端不要预先做哈希
     */
    open suspend fun login(
        username: String,
        password: String,
    ): ApiResult<LoginData> {
        val result = apiClient.post<LoginRequest, ApiEnvelope<LoginData>>(
            path = "auth/login",
            body = LoginRequest(username = username, password = password),
        )
        return when (result) {
            is ApiResult.Success -> result.data.toApiResult()
            is ApiResult.Failure -> result
        }
    }
}
