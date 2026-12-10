package com.qinxue.zz.snow.kmp.imsdk.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.qinxue.zz.snow.kmp.imsdk.IMClient

@Composable
fun IMScreen() {
    val text = remember { IMClient().getStrFromIMClient() }
    Text(text = text)
}
