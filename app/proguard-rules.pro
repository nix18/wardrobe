# kotlinx.serialization、OkHttp、Room、Hilt 均自带 consumer 规则，这里只补充项目特有的部分。

# ML Kit（姿态检测）的组件注册类由清单元数据里的类名反射创建（getDeclaredConstructor().newInstance()）。
# firebase-components 16.1.0 自带的规则只保留类名；R8 完整模式下不再隐式保留无参构造函数，注册类无法创建，
# 组件全部缺失，PoseDetection.getClient 时空指针（发布版“从照片生成动作”报错、脸部处理找不到头部）。
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }

# Apache Commons Net 引用了部分 Android 上不存在的类（仅在特定功能路径使用）
-dontwarn org.apache.commons.net.**

# OkHttp 可选依赖
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
