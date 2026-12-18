package com.qinxue.zz.snow.kmp.app.network

/**
 * 网络请求的统一结果。
 *
 * 调用方只需要在 [Success] 和 [Failure] 之间分支，不需要在业务代码里处理 Ktor 的异常类型。
 */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>

    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

/** 网络请求失败的原因分类。 */
sealed interface ApiError {
    /** 请求、连接或读取超时。 */
    data class Timeout(val cause: Throwable? = null) : ApiError

    /** 网络不可用、DNS 失败、连接被拒绝等 IO 错误。 */
    data class Network(val cause: Throwable? = null) : ApiError

    /** 服务端返回了非 2xx 状态码。 */
    data class Http(
        val statusCode: Int,
        val statusDescription: String,
        val body: String?,
    ) : ApiError

    /** 服务端返回了 2xx 且 HTTP 请求成功，但业务码不是 10000。 */
    data class Business(
        val code: Int,
        val msg: String?,
    ) : ApiError

    /** 响应/请求体转换或 JSON 解析失败。 */
    data class Serialization(val cause: Throwable? = null) : ApiError

    /** 未归类的异常。 */
    data class Unknown(val cause: Throwable? = null) : ApiError
}
