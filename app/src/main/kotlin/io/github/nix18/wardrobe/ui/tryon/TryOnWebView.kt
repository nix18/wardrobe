package io.github.nix18.wardrobe.ui.tryon

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.webkit.WebViewAssetLoader
import io.github.nix18.wardrobe.core.model.BodyProfile
import io.github.nix18.wardrobe.data.image.ImageStore
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File

/*
 * 3D 试穿场景的 Android 宿主。
 *
 * 场景本身是 assets/tryon 下的网页（three.js，源码在仓库根目录 tryon-web/），通过 WebViewAssetLoader
 * 以 https://appassets.androidplatform.net/ 同源方式加载：
 *   /assets/tryon/...  打包进 APK 的网页与人体模型数据
 *   /images/...        应用私有目录中的衣物照片（与网页同源，canvas 读取像素时不会被“污染”）
 * Kotlin → JS：window.WardrobeTryOn.setState(json) 等；JS → Kotlin：window.AndroidTryOn（TryOnBridge）。
 */

sealed interface TryOnStatus {
    data object Loading : TryOnStatus
    data object Ready : TryOnStatus
    data class Error(val message: String) : TryOnStatus
}

/** 控制 WebView 中的试穿场景；页面就绪前的调用会被缓存，就绪后补发最新状态 */
@Stable
class TryOnController {
    internal var webView: WebView? = null
    private var pageReady = false
    private var pendingState: String? = null

    /** 页面状态：加载中 / 已就绪 / 出错 */
    var status: TryOnStatus by mutableStateOf(TryOnStatus.Loading)
        private set

    /** 场景正在根据新状态重建（人体拟合、衣物生成） */
    var busy: Boolean by mutableStateOf(false)
        private set

    /** 截图回调（data:image/jpeg;base64,...） */
    var onSnapshot: ((String) -> Unit)? = null

    fun setState(json: String) {
        pendingState = json
        if (pageReady) {
            busy = true
            evaluate("window.WardrobeTryOn&&window.WardrobeTryOn.setState(${json.jsSafe()})")
        }
    }

    fun setView(view: String) = evaluate("window.WardrobeTryOn&&window.WardrobeTryOn.setView('$view')")

    fun resetView() = evaluate("window.WardrobeTryOn&&window.WardrobeTryOn.resetView()")

    fun setAutoRotate(on: Boolean) = evaluate("window.WardrobeTryOn&&window.WardrobeTryOn.setAutoRotate($on)")

    fun snapshot() = evaluate("window.WardrobeTryOn&&window.WardrobeTryOn.snapshot()")

    private fun evaluate(script: String) {
        if (pageReady) webView?.evaluateJavascript(script, null)
    }

    internal fun onPageReady() {
        pageReady = true
        status = TryOnStatus.Ready
        pendingState?.let(::setState)
    }

    internal fun onRendered() {
        busy = false
        if (status is TryOnStatus.Error) status = TryOnStatus.Ready
    }

    internal fun onError(message: String) {
        busy = false
        // 未就绪时的错误（如不支持 WebGL 2）是致命的；就绪后的错误（如某张图片加载失败）只记录日志
        if (!pageReady) status = TryOnStatus.Error(message) else Log.w(TAG, message)
    }

    internal fun onPageStarted() {
        pageReady = false
        status = TryOnStatus.Loading
    }

    /** JSON 本身是合法的 JS 表达式；仅需转义旧版引擎不接受的行分隔符 */
    private fun String.jsSafe(): String = replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")

    companion object {
        private const val TAG = "TryOn"
    }
}

/** JS → Kotlin 回调；方法在 WebView 的后台线程上调用，统一切回主线程 */
class TryOnBridge(private val controller: TryOnController) {
    private val main = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onReady(@Suppress("UNUSED_PARAMETER") payload: String) {
        main.post { controller.onPageReady() }
    }

    @JavascriptInterface
    fun onRendered(@Suppress("UNUSED_PARAMETER") payload: String) {
        main.post { controller.onRendered() }
    }

    @JavascriptInterface
    fun onError(message: String) {
        main.post { controller.onError(message) }
    }

    @JavascriptInterface
    fun onSnapshot(dataUrl: String) {
        main.post { controller.onSnapshot?.invoke(dataUrl) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TryOnWebView(controller: TryOnController, modifier: Modifier = Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier,
        factory = { context ->
            createWebView(context, controller).also { controller.webView = it }
        },
        onRelease = { webView ->
            controller.webView = null
            webView.destroy()
        },
    )
    // 页面不可见时暂停渲染循环，省电
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> controller.webView?.onPause()
                Lifecycle.Event.ON_RESUME -> controller.webView?.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createWebView(context: Context, controller: TryOnController): WebView {
    val debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    WebView.setWebContentsDebuggingEnabled(debuggable)
    val assetLoader = WebViewAssetLoader.Builder()
        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
        .addPathHandler(
            "/${ImageStore.IMAGE_DIR}/",
            WebViewAssetLoader.InternalStoragePathHandler(context, File(context.filesDir, ImageStore.IMAGE_DIR)),
        )
        .build()
    return WebView(context).apply {
        setBackgroundColor(Color.TRANSPARENT)
        settings.apply {
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = true
            cacheMode = WebSettings.LOAD_NO_CACHE
        }
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = WebView.OVER_SCROLL_NEVER
        addJavascriptInterface(TryOnBridge(controller), "AndroidTryOn")
        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                assetLoader.shouldInterceptRequest(request.url)

            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                controller.onPageStarted()
            }

            // 只允许加载本地页面
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true
        }
        loadUrl(TRYON_URL)
    }
}

private const val TRYON_URL = "https://appassets.androidplatform.net/assets/tryon/index.html"
private const val IMAGE_BASE = "https://appassets.androidplatform.net/"

/** 组装传给网页的场景状态 */
object TryOnSceneJson {

    fun build(profile: BodyProfile, garments: List<WearableGarment>, background: Int, dark: Boolean, autoRotate: Boolean): String =
        buildJsonObject {
            put("body", body(profile))
            put("garments", buildJsonArray { garments.forEach { add(garment(it)) } })
            put(
                "theme",
                buildJsonObject {
                    put("background", "#%06X".format(background and 0xFFFFFF))
                    put("dark", dark)
                },
            )
            put("autoRotate", autoRotate)
        }.toString()

    private fun body(p: BodyProfile): JsonObject = buildJsonObject {
        put("id", p.id)
        put("gender", p.gender.name)
        put("heightCm", p.heightCm)
        put("weightKg", p.weightKg)
        put("bustCm", p.bustCm)
        put("waistCm", p.waistCm)
        put("hipCm", p.hipCm)
        put("shoulderCm", p.shoulderCm)
        put("inseamCm", p.inseamCm)
        put("skinColor", "#%06X".format((p.skinColor and 0xFFFFFF).toInt()))
    }

    private fun garment(g: WearableGarment): JsonObject = buildJsonObject {
        put("id", g.id)
        put("type", g.resolved.type.name)
        put("sleeve", g.resolved.sleeve.name)
        put("fit", g.resolved.fit.name)
        put("length", g.resolved.length)
        g.imageFile?.let { put("imageUrl", IMAGE_BASE + it) }
        g.bbox?.let { box ->
            put("bbox", JsonArray(listOf(box.left, box.top, box.right, box.bottom).map { JsonPrimitive(it) }))
        }
    }
}
