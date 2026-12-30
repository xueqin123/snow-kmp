package com.qinxue.zz.snow.kmp.app.network.api.auth

import com.qinxue.zz.snow.kmp.app.network.ApiClient
import com.qinxue.zz.snow.kmp.app.network.api.auth.model.LoginReq
import com.qinxue.zz.snow.kmp.app.network.api.auth.model.LoginRes
import com.qinxue.zz.snow.kmp.app.network.base.SnowResult


open class AuthApi(private val apiClient:ApiClient = ApiClient) {
    /**
     * 登录。
     */
    open suspend fun login(
        username: String,
        password: String,
    ): SnowResult<LoginRes> {
        return apiClient.post<LoginReq, LoginRes>(
            path = "auth/login",
            body = LoginReq(username = username, password = password),
        )
    }
}
