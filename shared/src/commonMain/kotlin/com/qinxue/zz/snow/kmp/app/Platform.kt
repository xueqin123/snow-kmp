package com.qinxue.zz.snow.kmp.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
