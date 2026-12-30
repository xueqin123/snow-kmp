package com.qinxue.zz.snow.kmp.app.network.api.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginReq(
    val username: String,
    val password: String,
)