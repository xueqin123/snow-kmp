package com.qinxue.zz.snow.kmp.app.context

import com.qinxue.zz.snow.kmp.imsdk.ui.IosSnowIMUIContext
import com.qinxue.zz.snow.kmp.imsdk.ui.SnowIMUIContext

class IosSnowAppContext : SnowAppContext {
    override fun getSnowIMUIContext(): SnowIMUIContext {
        return IosSnowIMUIContext()
    }
}