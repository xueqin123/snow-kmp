package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.IosSnowIMContext
import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext

class IosSnowIMUIContext : SnowIMUIContext() {

    override fun getSnowIMContext(): SnowIMContext = IosSnowIMContext()
}
