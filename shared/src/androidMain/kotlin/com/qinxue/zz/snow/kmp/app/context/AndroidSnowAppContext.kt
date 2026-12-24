package com.qinxue.zz.snow.kmp.app.context

import android.content.Context
import com.qinxue.zz.snow.kmp.imsdk.ui.AndroidSnowIMUIContext
import com.qinxue.zz.snow.kmp.imsdk.ui.SnowIMUIContext

class AndroidSnowAppContext(val appContext: Context) : SnowAppContext {
    override fun getSnowIMUIContext(): SnowIMUIContext {
        return AndroidSnowIMUIContext(appContext)
    }
}