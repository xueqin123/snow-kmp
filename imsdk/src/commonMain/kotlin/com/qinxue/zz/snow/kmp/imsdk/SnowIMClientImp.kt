package com.qinxue.zz.snow.kmp.imsdk

import com.qinxue.zz.snow.kmp.imsdk.db.dao.SnowIMConversationDao
import com.qinxue.zz.snow.kmp.imsdk.db.dao.SnowIMDaoManager

class SnowIMClientImp(private val snowIMContext: SnowIMContext): SnowIMClient {
    private val daoManager = SnowIMDaoManager()

    override suspend fun login(uid: String, token: String, appId: String) {
        daoManager.init(snowIMContext, appId, uid)
        daoManager.getDao<SnowIMConversationDao>().getConversationAllList()
    }

    override fun logOut() {
    }
}
