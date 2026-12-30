package com.qinxue.zz.snow.kmp.app.network.api.user

import com.qinxue.zz.snow.kmp.app.network.ApiClient
import com.qinxue.zz.snow.kmp.app.network.api.user.model.CreateUserReq
import com.qinxue.zz.snow.kmp.app.network.api.user.model.CreateUserRes
import com.qinxue.zz.snow.kmp.app.network.base.SnowResult


class UserApi(private val apiClient: ApiClient = ApiClient) {
    suspend fun createUser(userName: String, password: String):SnowResult<CreateUserRes> {
        return apiClient.put<CreateUserReq, CreateUserRes>("user/create",CreateUserReq(userName,userName, password))
    }
}