package com.qinxue.zz.snow.kmp.app.network.api.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRes(
    val appKey: String,
    val uid: String,
    val token: String,
)