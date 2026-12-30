package com.qinxue.zz.snow.kmp.app.network.api.user.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserReq(
    val name: String,
    val username: String,
    val password: String,
    val type: Int = 2,
    val portrait: String? = null,
)