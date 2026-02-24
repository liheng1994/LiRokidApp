package com.liheng.lirokidapp.data.repository

import android.util.Log
import com.rokid.cxr.client.extend.CxrApi
import com.rokid.cxr.client.extend.infos.IconInfo
import com.rokid.cxr.client.extend.listeners.BatteryLevelUpdateListener
import com.rokid.cxr.client.extend.listeners.CustomViewListener

class CustomViewRepository {

    private val tag = "CustomViewRepository"

    fun setCustomViewListener(listener: CustomViewListener?) {
        Log.d(tag, "setCustomViewListener listener=${listener != null}")
        CxrApi.getInstance().setCustomViewListener(listener)
    }

    fun setBatteryLevelUpdateListener(listener: BatteryLevelUpdateListener?) {
        Log.d(tag, "setBatteryLevelUpdateListener listener=${listener != null}")
        CxrApi.getInstance().setBatteryLevelUpdateListener(listener)
    }

    fun openCustomView(json: String) {
        Log.d(tag, "openCustomView")
        CxrApi.getInstance().openCustomView(json)
    }

    fun closeCustomView() {
        Log.d(tag, "closeCustomView")
        CxrApi.getInstance().closeCustomView()
    }

    fun updateCustomView(json: String) {
        Log.d(tag, "updateCustomView")
        CxrApi.getInstance().updateCustomView(json)
    }

    fun sendCustomViewIcons(icons: List<IconInfo>) {
        Log.d(tag, "sendCustomViewIcons count=${icons.size}")
        CxrApi.getInstance().sendCustomViewIcons(icons)
    }
}
