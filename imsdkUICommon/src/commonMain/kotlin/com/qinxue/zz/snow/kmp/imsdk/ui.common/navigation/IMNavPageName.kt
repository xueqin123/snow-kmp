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

val IMNavConfig = SavedStateConfiguration {
    serializersModule = HomeSerializersModule + ImsdkUISerializersModule
}

