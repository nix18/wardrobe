#!/usr/bin/env bash
# 在模拟器上冒烟测试发布版 APK（经 R8 压缩、混淆）：安装、启动、同意隐私政策，依次打开主要页面，
# 包括“我的”页的统计与入口。任何一步找不到预期界面、或应用崩溃，即失败。截图保存在 build/device-shots。
# 用法：smoke_test.sh app.apk（在 reactivecircus/android-emulator-runner 的 script 里运行）
set -euo pipefail

apk="$1"
pkg=io.github.nix18.wardrobe
ui() { python3 .github/scripts/device_ui.py "$@"; }
back() { adb shell input keyevent KEYCODE_BACK; sleep 1.5; }

# 只靠清单类名反射创建的组件注册类（ML Kit）要保留构造函数，否则运行到姿态检测时才空指针，界面冒烟测试覆盖不到
python3 .github/scripts/check_registrars.py \
  app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml "$apk"

# 部分手机的安装器只认 META-INF 里的 v1 签名文件，没有就报“安装包内没有签名文件”，模拟器上装得上也发现不了。
# minSdk ≥ 24 时 apksigner 默认不检查 v1，按 API 23 验证才会要求并校验它
tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
if ! "$tools/apksigner" verify --verbose --min-sdk-version 23 "$apk" | grep -q "Verified using v1 scheme (JAR signing): true"; then
  echo "APK 没有 v1（JAR）签名" >&2
  exit 1
fi

adb install -r "$apk"
adb logcat -c || true

# API 34 模拟器上逐一验证本地化欢迎页，最后以简体中文跑完整流程。
check_welcome() {
  adb shell cmd locale set-app-locales "$pkg" --locales "$1"
  adb shell am force-stop "$pkg"
  adb shell am start -W -n "$pkg/.MainActivity"
  ui wait "$2" 90
}

check_welcome en-US "Welcome to Wardrobe"
check_welcome fr-FR "Bienvenue dans Wardrobe"
check_welcome pt-BR "Boas-vindas ao Wardrobe"
check_welcome es-ES "Te damos la bienvenida a Wardrobe"
check_welcome de-DE "Willkommen bei Wardrobe"
check_welcome ja-JP "Wardrobe へようこそ"
check_welcome zh-Hant-TW "歡迎使用小衣櫃"
check_welcome zh-Hans-CN "欢迎使用小衣柜"

# 首次启动：隐私政策同意弹窗
ui shot 01-consent
ui tap 同意
ui wait 衣柜还是空的
ui shot 02-wardrobe
ui alive "$pkg"

# 从应用内切换语言，重启后仍然生效，并可以恢复跟随系统。
ui tap 我的 last
ui scroll-to 语言
ui tap 语言
ui wait 跟随系统
ui tap English
ui wait Profile
adb shell am force-stop "$pkg"
adb shell am start -W -n "$pkg/.MainActivity"
ui wait Profile
ui tap Profile last
ui scroll-to Language
ui tap Language
ui tap "Follow system"
adb shell cmd locale get-app-locales "$pkg" | grep -F '[]'
adb shell cmd locale set-app-locales "$pkg" --locales zh-Hans-CN
adb shell am force-stop "$pkg"
adb shell am start -W -n "$pkg/.MainActivity"
ui wait 我的

# “我的”页：四项统计分别进入衣柜（全部 / 只看收藏）、试穿记录与模特管理
ui tap 我的 last
ui wait "AI 服务"
ui shot 03-me
ui tap 收藏 first
ui wait 衣柜还是空的
ui checked 只看收藏 true
ui shot 04-me-favorites
ui alive "$pkg"

ui tap 我的 last
ui wait "AI 服务"
ui tap 衣物 first
ui wait 衣柜还是空的
ui checked 只看收藏 false
ui shot 05-me-garments

ui tap 我的 last
ui wait "AI 服务"
ui tap 试穿 first
ui wait 生成的试穿效果会保存在这里
ui shot 06-me-outfits
ui alive "$pkg"

ui tap 我的 last
ui wait "AI 服务"
ui tap 模特 first
ui wait 添加模特
ui shot 07-me-models
back

# 设置里的二级页面
ui tap "AI 服务"
ui wait "还没有 AI 服务"
ui shot 08-providers
back
ui scroll-to 关于
ui tap 关于
ui scroll-to 隐私政策
ui shot 09-about
ui tap 隐私政策
ui wait "Yujia Kang"
ui shot 10-privacy
back
ui scroll-to 开源许可
ui tap 开源许可
ui wait "Dagger / Hilt"
ui shot 11-licenses
back
back

# 其他顶级页面
ui tap 搜索 last
ui wait 以图查重
ui shot 12-search
ui tap 试穿 last
ui wait "AI 试穿"
ui shot 13-tryon
ui alive "$pkg"
echo "smoke test passed"
