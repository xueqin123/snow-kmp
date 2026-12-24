package com.qinxue.zz.snow.kmp.app.context

import com.qinxue.zz.snow.kmp.imsdk.ui.SnowIMUIContext

/**
 * app 层 context 包装
 */
interface SnowAppContext {
    fun getSnowIMUIContext(): SnowIMUIContext
}