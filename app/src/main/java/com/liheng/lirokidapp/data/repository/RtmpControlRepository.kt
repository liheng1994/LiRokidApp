package com.liheng.lirokidapp.data.repository

import android.util.Log
import com.rokid.cxr.Caps
import com.rokid.cxr.client.extend.CxrApi
import com.rokid.cxr.client.extend.listeners.CustomCmdListener
import com.rokid.cxr.client.utils.ValueUtil

class RtmpControlRepository {

    private val tag = "RtmpControlRepository"
    private var onCustomCmdReceived: ((String?, Caps?) -> Unit)? = null

    private val customCmdListener = object : CustomCmdListener {
        override fun onCustomCmd(name: String?, caps: Caps?) {
            Log.d(tag, "onCustomCmd name=$name caps=$caps")
            onCustomCmdReceived?.invoke(name, caps)
        }
    }

    fun setOnCustomCmdReceived(callback: ((String?, Caps?) -> Unit)?) {
        onCustomCmdReceived = callback
        Log.d(tag, "setOnCustomCmdReceived set=${callback != null}")
    }

    fun registerCustomCmdListener() {
        CxrApi.getInstance().setCustomCmdListener(customCmdListener)
        Log.d(tag, "registerCustomCmdListener")
    }

    fun unregisterCustomCmdListener() {
        CxrApi.getInstance().setCustomCmdListener(null)
        Log.d(tag, "unregisterCustomCmdListener")
    }

    fun sendCustomCmd(name: String, caps: Caps): ValueUtil.CxrStatus? {
        val status = CxrApi.getInstance().sendCustomCmd(name, caps)
        Log.d(tag, "sendCustomCmd name=$name status=$status caps=$caps")
        return status
    }

    fun capsOf(vararg values: String): Caps {
        return Caps().apply { values.forEach { write(it) } }
    }

    fun capsToDebugString(caps: Caps?): String {
        if (caps == null) return "null"
        return buildString {
            append("size=")
            append(caps.size())
            append(" [")
            for (i in 0 until caps.size()) {
                if (i > 0) append(", ")
                append(i)
                append("=")
                val v = runCatching { caps.at(i) }.getOrNull()
                val valueString = v?.let {
                    runCatching { it.getString() }.getOrNull()
                        ?: runCatching { it.getInt().toString() }.getOrNull()
                        ?: runCatching { it.getLong().toString() }.getOrNull()
                        ?: "obj"
                } ?: "null"
                append(valueString)
            }
            append("]")
        }
    }
}
