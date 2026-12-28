package com.qinxue.zz.snow.kmp.app.network.base

import kotlinx.serialization.Serializable

/** 服务端统一的成功业务码。 */
const val API_SUCCESS_CODE: Int = 10000

/**
 * 服务端统一响应外层结构：`{ "code": 10000, "msg": "Success!", "data": ... }`。
 *
 * 业务失败时 HTTP 状态码通常仍是 200，所以需要解析 [code] 判断请求是否成功。
 */
@Serializable
data class ApiEnvelope<T>(
    val code: Int,
    val msg: String? = null,
    val data: T? = null,
)

/**
 * 把外层响应转换为 [ApiResult]：
 * 非成功业务码映射为 [ApiError.Business]；成功但缺少 data 说明响应结构不符合预期。
 */
internal fun <T> ApiEnvelope<T>.toApiResult(): ApiResult<T> {
    if (code != API_SUCCESS_CODE) {
        return ApiResult.Failure(ApiError.Business(code, msg))
    }
    val payload = data
        ?: return ApiResult.Failure(
            ApiError.Serialization(
                IllegalStateException("API response has code=$API_SUCCESS_CODE but data is null"),
            ),
        )
    return ApiResult.Success(payload)
}
