package com.qinxue.zz.snow.kmp.imsdk.ui

import com.qinxue.zz.snow.kmp.imsdk.IMClient

class IMSdkUI {
    public fun getFromSDKUI(): String {
        return "UI_${IMClient().getStrFromIMClient()}"
    }
}