package com.qinxue.zz.snow.kmp.app.network.env

enum class Env(val value: Int) {
    RELEASE(0),
    DEV(1);

    companion object {
        fun fromCode(env: Int): Env = Env.entries.firstOrNull { it.value == env } ?:Env.RELEASE
    }
}