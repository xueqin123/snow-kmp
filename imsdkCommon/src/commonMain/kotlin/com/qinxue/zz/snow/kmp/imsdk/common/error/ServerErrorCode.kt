package com.qinxue.zz.snow.kmp.imsdk.common.error

/**
 * 服务端业务返回码，迁移自 snow-cloud 的 `ResultCode`。
 *
 * @property code 业务返回码
 * @property message 返回码对应的默认描述
 */
enum class ServerErrorCode(
    val code: Int,
    val message: String,
) {
    COMMON_SUCCESS(10000, "success"),
    COMMON_SERVER_ERROR(10001, "Server Failed!"),
    COMMON_NOT_IMPLEMENT(10002, "not implement"),
    COMMON_INVALID_PARAMETER(10003, "invalid parameter."),
    COMMON_NOT_FOUND(10004, "not found"),
    COMMON_METHOD_NOT_SUPPORT(10005, "http method not support."),
    COMMON_SIGN_ERROR(10006, "signature not passed."),
    COMMON_UNAUTHORIZED_ERROR(10007, "unauthorized."),
    COMMON_NO_SERVER_ERROR(10008, "no server."),
    COMMON_KAFKA_PRODUCE_ERROR(10009, "kafka produce error."),
    COMMON_SERVER_NOT_AVAILABLE(10010, "server not available."),

    // USER PART ERROR. [11000, 12000)
    USER_ERROR_COMMON_ERROR(11000, "user module common error."),
    USER_ERROR_UID_NOT_EXISTS(11001, "user id not exists."),

    // GROUP PART ERROR. [12000, 13000)
    GROUP_ERROR_COMMON_ERROR(12000, "group module common error."),
    GROUP_ERROR_INVALID_GROUP_ID(12001, "group id invalid."),
    GROUP_ERROR_MEMBER_NOT_IN(12002, "member not in group."),
    GROUP_ERROR_MEMBER_ALREADY_IN(12003, "member already in group."),
    GROUP_ERROR_MEMBER_INADEQUATE(12004, "member are inadequate."),

    // APP PART ERROR. [13000, 14000)
    APP_ERROR_COMMON_ERROR(13000, "app module common error."),
    APP_ERROR_KEY_INVALID(13001, "app key is invalid."),
    APP_ERROR_TOKEN_CREATE_ERROR(13002, "token cannot be made."),
    APP_ERROR_TOKEN_INVALID(13003, "token is invalid."),

    // File Upload. [14000, 15000)
    UPLOAD_FILE_COMMON_ERROR(14000, "File Upload common error."),
    UPLOAD_FILE_EMPTY(14001, "File empty."),
    UPLOAD_FILE_UPLOAD_PARAMETER_ERROR(14002, "File upload Parameters error."),
    UPLOAD_FILE_UPLOAD_ERROR(14003, "File upload error."),
    ;

    fun success(): Boolean = code == COMMON_SUCCESS.code

    companion object {
        fun fromCode(code: Int): ServerErrorCode? = entries.firstOrNull { it.code == code }
        fun getMsg(code: Int): String? = fromCode(code)?.message
    }
}
