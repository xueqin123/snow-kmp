package com.qinxue.zz.snow.kmp.imsdk.ui.common.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.plus
import kotlinx.serialization.modules.polymorphic


//-------------------------app----------------------

@Serializable
data object DebugNavKey : NavKey

@Serializable
data object LoginNavKey : NavKey

@Serializable
data object LoginRegisterNavKey : NavKey

@Serializable
data object HomNavKey : NavKey


/**
 * app 层开始
 */
val AppModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(LoginNavKey::class, LoginNavKey.serializer())
        subclass(LoginRegisterNavKey::class, LoginRegisterNavKey.serializer())
        subclass(DebugNavKey::class, DebugNavKey.serializer())
        subclass(HomNavKey::class, HomNavKey.serializer())
    }
}

//-------------------------imsdkUI----------------------
@Serializable
data object ImsdkHomeNavKey : NavKey

val IMUIModule: SerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(ImsdkHomeNavKey::class, ImsdkHomeNavKey.serializer())
    }
}

val IMNavConfig = SavedStateConfiguration {
    serializersModule = (AppModule
            + IMUIModule)
}

