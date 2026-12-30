package com.qinxue.zz.snow.kmp.app.sp
import com.russhwolf.settings.Settings

object SnowPreferences{
    val settings: Settings = Settings()
    private var appId: String = ""
    private var uid: String = ""
    private var prefix: String = ""
    fun init(appId: String, uid: String) {
        prefix = "${appId}_${uid}"
    }

}