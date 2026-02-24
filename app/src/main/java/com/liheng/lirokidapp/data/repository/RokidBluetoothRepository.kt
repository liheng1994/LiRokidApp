package com.liheng.lirokidapp.data.repository

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log
import com.rokid.cxr.client.extend.CxrApi
import com.rokid.cxr.client.extend.callbacks.BluetoothStatusCallback

/**
 * Rokid SDK wrapper aligned with the device-connection document API:
 * - initBluetooth(context, device, callback)
 * - connectBluetooth(context, socketUuid, macAddress, callback)
 * - deinitBluetooth()
 */
class RokidBluetoothRepository {
    private val tag = "RokidBluetoothRepo"

    fun isSdkBluetoothConnected(): Boolean = CxrApi.getInstance().isBluetoothConnected

    fun initBluetooth(context: Context, device: BluetoothDevice?, callback: BluetoothStatusCallback) {
        Log.d(tag, "initBluetooth device=${device?.address}")
        CxrApi.getInstance().initBluetooth(context, device, callback)
    }

    fun connectBluetooth(
        context: Context,
        socketUuid: String,
        macAddress: String,
        callback: BluetoothStatusCallback,
        onStep: (String) -> Unit,
    ) {
        onStep("sdk.connectBluetooth.call.4arg")
        Log.d(tag, "connectBluetooth using documented 4-arg API")
        CxrApi.getInstance().connectBluetooth(context, socketUuid, macAddress, callback)
    }

    fun deinitBluetooth() {
        Log.d(tag, "deinitBluetooth")
        CxrApi.getInstance().deinitBluetooth()
    }
}
