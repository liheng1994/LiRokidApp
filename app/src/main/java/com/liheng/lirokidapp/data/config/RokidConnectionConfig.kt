package com.liheng.lirokidapp.data.config

import android.content.Context
import com.liheng.lirokidapp.R
import com.liheng.lirokidapp.dataBeans.CONSTANT

/**
 * Connection config for SDK versions that still require legacy credential parameters.
 * The device-connection doc shows a 4-arg connect API, but SDK 1.0.3 exposes a 6-arg overload.
 */
data class RokidConnectionConfig(
    val legacyClientSecret: String = CONSTANT.CLIENT_SECRET,
    val legacySnRawResId: Int = R.raw.sn_6101e2e5ec2f4c5abadc3597066af969,
)

fun RokidConnectionConfig.loadLegacySnEncryptContent(context: Context): ByteArray {
    return context.resources.openRawResource(legacySnRawResId).use { it.readBytes() }
}
