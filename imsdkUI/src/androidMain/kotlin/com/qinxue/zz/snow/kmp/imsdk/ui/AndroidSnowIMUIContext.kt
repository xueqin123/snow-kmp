package com.qinxue.zz.snow.kmp.imsdk.ui

import android.content.Context
import com.qinxue.zz.snow.kmp.imsdk.AndroidSnowIMContext
import com.qinxue.zz.snow.kmp.imsdk.SnowIMContext

class AndroidSnowIMUIContext(private val context: Context): SnowIMUIContext() {
    override fun getSnowIMContext(): SnowIMContext {
        return AndroidSnowIMContext(context)
    }
}