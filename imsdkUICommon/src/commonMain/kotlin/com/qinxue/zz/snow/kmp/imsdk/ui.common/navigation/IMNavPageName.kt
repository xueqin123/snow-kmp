package com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.plus
import kotlinx.serialization.modules.polymorphic

@Serializable
data object ImsdkHomeRoute : NavKey

@Serializable
data object HomeRoute : NavKey

/**
 * 登录页面
 */
@Serializable
data object LoginRoute : NavKey

/**
 * 注册页面
 */
@Serializable
data object LoginRegisterRoute : NavKey

//ios 需要显式
val ImsdkUISerializersModule: SerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(ImsdkHomeRoute::class, ImsdkHomeRoute.serializer())
    }
}

val HomeSerializersModule: SerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(HomeRoute::class, HomeRoute.serializer())
    }
}
val LoginScreenModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(LoginRoute::class, LoginRoute.serializer())
        subclass(LoginRegisterRoute::class, LoginRegisterRoute.serializer())
    }
}

val IMNavConfig = SavedStateConfiguration {
    serializersModule = (HomeSerializersModule
            + ImsdkUISerializersModule
            + LoginScreenModule)
}

