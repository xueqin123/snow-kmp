package com.qinxue.zz.snow.kmp.app.network.base

import com.qinxue.zz.snow.kmp.imsdk.common.error.ServerErrorCode
import kotlinx.serialization.Serializable


/**
 * 服务端统一响应外层结构：`{ "code": 10000, "msg": "Success!", "data": ... }`。
 *
 * 业务失败时 HTTP 状态码通常仍是 200，所以需要解析 [code] 判断请求是否成功。
 */
@Serializable
data class SnowResult<T>(
    val code: Int,
    val msg: String? = null,
    val data: T? = null
)

fun <T> SnowResult<T>.isSuccess(): Boolean {
    return code == ServerErrorCode.COMMON_SUCCESS.code
}
