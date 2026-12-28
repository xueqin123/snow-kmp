package com.qinxue.zz.snow.kmp.app.network.base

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

fun ApiError.toErrorMessage(): String = when (this) {
    is ApiError.Business -> "业务错误码 code:$code message:$msg"
    is ApiError.Timeout -> "请求超时，请稍后重试"
    is ApiError.Network -> "网络连接失败，请检查网络"
    is ApiError.Http -> "服务异常（HTTP $statusCode）"
    is ApiError.Serialization -> "数据解析失败，请稍后重试"
    is ApiError.Unknown -> "登录失败，请稍后重试"
}