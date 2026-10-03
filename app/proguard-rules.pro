# kotlinx.serialization、OkHttp、Room、Hilt 均自带 consumer 规则，这里只补充项目特有的部分。

# WebView JS 桥接（3D 试穿）
-keepclassmembers class io.github.nix18.wardrobe.ui.tryon.TryOnBridge {
    @android.webkit.JavascriptInterface <methods>;
}

# Apache Commons Net 引用了部分 Android 上不存在的类（仅在特定功能路径使用）
-dontwarn org.apache.commons.net.**

# OkHttp 可选依赖
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
