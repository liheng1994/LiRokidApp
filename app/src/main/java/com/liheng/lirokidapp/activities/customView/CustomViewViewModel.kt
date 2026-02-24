package com.liheng.lirokidapp.activities.customView

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Base64
import android.util.Log
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import com.rokid.cxr.client.extend.infos.IconInfo
import com.rokid.cxr.client.extend.listeners.CustomViewListener
import com.liheng.lirokidapp.R
import com.liheng.lirokidapp.data.repository.CustomViewRepository
import com.liheng.lirokidapp.dataBeans.selfView.ImageViewProps
import com.liheng.lirokidapp.dataBeans.selfView.RelativeLayoutProps
import com.liheng.lirokidapp.dataBeans.selfView.SelfViewJson
import com.liheng.lirokidapp.dataBeans.selfView.TextViewProps
import com.liheng.lirokidapp.dataBeans.selfView.UpdateViewJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CustomViewViewModel(
    private val repository: CustomViewRepository = CustomViewRepository()
) : ViewModel() {

    private val tag = "CustomViewViewModel"
    private val maxLogChunk = 1000

    private val _isCustomViewRunning = MutableStateFlow(false)
    val isCustomViewRunning = _isCustomViewRunning.asStateFlow()

    private val _iconSent = MutableStateFlow(false)
    val iconSent = _iconSent.asStateFlow()

    private var currentLogoName = "logo"

    private val customViewListener = object : CustomViewListener {
        override fun onIconsSent() {
            Log.d(tag, "customView.onIconsSent")
            _iconSent.value = true
        }

        override fun onOpened() {
            Log.d(tag, "customView.onOpened")
            _isCustomViewRunning.value = true
        }

        override fun onOpenFailed(code: Int) {
            Log.e(tag, "customView.onOpenFailed code=$code")
            _isCustomViewRunning.value = false
        }

        override fun onUpdated() {
            Log.d(tag, "customView.onUpdated")
        }

        override fun onClosed() {
            Log.d(tag, "customView.onClosed")
            _isCustomViewRunning.value = false
        }
    }

    fun setCustomSceneListener(toSet: Boolean) {
        repository.setCustomViewListener(if (toSet) customViewListener else null)
    }

    fun ensureIconsUploaded(context: Context) {
        if (_iconSent.value) return
        uploadIcon(context)
    }

    fun ensureCustomViewOpened() {
        if (_isCustomViewRunning.value) return
        val json = buildCustomViewJson().toJson()
        Log.d(tag, "customView.open requested; force close stale view first")
        try {
            repository.closeCustomView()
        } catch (t: Throwable) {
            Log.w(tag, "customView.preClose ignored", t)
        }
        logLong("customView.open json=", json)
        repository.openCustomView(json)
    }

    fun closeCustomViewIfOpen() {
        if (_isCustomViewRunning.value) {
            Log.d(tag, "customView.close requested")
            repository.closeCustomView()
        }
    }

    fun refreshOverlay() {
        if (!_isCustomViewRunning.value) return
        val update = UpdateViewJson().apply {
            updateList.add(UpdateViewJson.UpdateJson(id = "clockText").apply {
                props["text"] = nowClockText()
            })
        }
        val json = update.toJson()
        Log.d(tag, "customView.update json=$json")
        repository.updateCustomView(json)
    }

    fun initializeOverlay(context: Context) {
        ensureIconsUploaded(context)
    }

    private fun buildCustomViewJson(): SelfViewJson {
        val root = SelfViewJson().apply {
            type = "RelativeLayout"
            props = RelativeLayoutProps().apply {
                id = "root"
                layout_width = "match_parent"
                layout_height = "match_parent"
                backgroundColor = "#00000000"
                paddingStart = "24dp"
                paddingEnd = "24dp"
                paddingTop = "24dp"
                paddingBottom = "20dp"
            }.toJson()
        }

        val centerLogoContainer = SelfViewJson().apply {
            type = "RelativeLayout"
            props = RelativeLayoutProps().apply {
                id = "logoContainer"
                layout_width = "140dp"
                layout_height = "140dp"
                layout_centerInParent = "true"
            }.toJson()
            children = listOf(
                SelfViewJson().apply {
                    type = "ImageView"
                    props = ImageViewProps().apply {
                        id = "centerLogo"
                        layout_width = "140dp"
                        layout_height = "140dp"
                        name = currentLogoName
                        scaleType = "fit_center"
                    }.toJson()
                }
            )
        }

        val clockContainer = SelfViewJson().apply {
            type = "RelativeLayout"
            props = RelativeLayoutProps().apply {
                id = "clockWrap"
                layout_width = "wrap_content"
                layout_height = "wrap_content"
                layout_aliginParentStart = "true"
                layout_aliginParentBottom = "true"
                marginStart = "8dp"
                marginBottom = "8dp"
            }.toJson()
            children = listOf(
                SelfViewJson().apply {
                    type = "TextView"
                    props = TextViewProps().apply {
                        id = "clockText"
                        layout_width = "wrap_content"
                        layout_height = "wrap_content"
                        text = nowClockText()
                        textColor = "#CCFFFFFF"
                        textSize = "18sp"
                        textStyle = "bold"
                    }.toJson()
                }
            )
        }

        root.children = listOf(centerLogoContainer, clockContainer)
        return root
    }

    private fun nowClockText(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    fun uploadIcon(context: Context) {
        try {
            Log.d(tag, "uploadIcon.start")
            val icon1Drawable = context.resources.getDrawable(R.drawable.icon1, null)
            val icon1Base64 = drawableToPngBase64(icon1Drawable)

            val logoDrawable = context.resources.getDrawable(R.drawable.logo, null)
            val logoBase64 = drawableToPngBase64(logoDrawable)

            val icon1Info = IconInfo("icon1", icon1Base64)
            val logoInfo = IconInfo("logo", logoBase64)
            currentLogoName = "logo"

            repository.sendCustomViewIcons(listOf(icon1Info, logoInfo))
            Log.d(tag, "uploadIcon.sent")
        } catch (e: Exception) {
            Log.e(tag, "uploadIcon.failed", e)
        }
    }

    private fun drawableToPngBase64(drawable: Drawable): String {
        val bitmap = drawableToBitmap(drawable)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val result = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        outputStream.close()
        return result
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) return drawable.bitmap
        val bitmap = createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun logLong(prefix: String, content: String) {
        if (content.length <= maxLogChunk) {
            Log.d(tag, prefix + content)
            return
        }
        Log.d(tag, "$prefix(length=${content.length})")
        var start = 0
        while (start < content.length) {
            val end = minOf(start + maxLogChunk, content.length)
            Log.d(tag, content.substring(start, end))
            start = end
        }
    }
}
