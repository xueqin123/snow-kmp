package com.qinxue.zz.snow.kmp.app.screen.debug.sp

import com.russhwolf.settings.Settings

object EnvSp {
    private val settings: Settings = Settings()
    var env: Int
        get() = settings.getInt("debug_env", 0)
        set(value) {
            settings.putInt("debug_env", value)
        }
}