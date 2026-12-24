package com.qinxue.zz.snow.kmp.app

import androidx.compose.ui.window.ComposeUIViewController
import com.qinxue.zz.snow.kmp.app.context.IosSnowAppContext

fun MainViewController() = ComposeUIViewController { App(IosSnowAppContext()) }
