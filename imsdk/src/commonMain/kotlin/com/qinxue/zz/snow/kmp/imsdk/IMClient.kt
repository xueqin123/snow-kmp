package com.qinxue.zz.snow.kmp.imsdk

import com.qinxue.zz.snow.kmp.imsdk.common.IMCommon

class IMClient {
    fun getStrFromIMClient(): String {
        return "IMClient_${IMCommon().getStrFromCommon()}"
    }
}
