# 验证与发布

## 开发验证

需要 JDK 21、Android SDK 37。提交前按影响范围运行测试；界面改动检查截图，生成逻辑改动还需用已配置的真实接口验证。

```sh
./gradlew :core:model:test :core:ai:test :core:domain:test :core:vector:test :core:sync:test :app:testDebugUnitTest :app:assembleDebug :app:assemblePreview
./gradlew :app:testDebugUnitTest -Pscreenshots --tests '*ScreenshotTest*'
```

`SheetExperiment` 默认跳过，只有 `WARDROBE_EXPERIMENT=1` 才调用付费接口；配置在原实验使用的 `.wardrobe-poc.env`，不得提交密钥。
`WARDROBE_BACKGROUND` 可为 `background-window` 等内置 id 或本地图片路径；`WARDROBE_EXTRACT_BACKGROUND=1` 对路径先提取一次背景；
`WARDROBE_VIEWS=BACK` 验证单背面，`WARDROBE_TOGETHER=1` 验证拼图。实际出图保存到 `build/sheet-experiment`。

## PR 与应用发布

1. PR 的一个 CI 作业跑单元测试、Debug、Preview 和截图。避免同一分支 push 与 pull_request 重复构建。
2. 可在 CI 的 workflow_dispatch 勾选 `release_check` 提前做 R8 冒烟；日常不重复运行，正式发布总会验证最终签名包。
3. 合并后写好 `docs/releases/v1.0.15.md`，新建 `v1.0.15` 标签或从 main 手动触发 Release。
4. Release 验证提交已在 main、说明存在，构建发布签名 APK，核对证书不是调试证书，运行模拟器冒烟和 v1/v2 签名验证。
5. 成功后创建 Release，附 APK 与 R8 mapping。签名临时文件在成功或失败时都删除；Secret 不输出。
6. 版本名来自标签，versionCode 来自提交数，必须高于上次发布；证书必须与旧版一致，保证覆盖升级。

GitHub 推送工作流文件需要 `workflow` 权限：`gh auth refresh -h github.com -s workflow`。不应把权限错误误判成代码错误。

## 公开网站

应用仓库为私有，公开 APK 发布到 `nix18/wardrobe-website`。在网站仓库运行：

```sh
npm run release -- 1.0.15 --source-repo nix18/clothes-app-workspace --summary "一句话更新摘要"
git add src/content/releases && git commit -m "发布 v1.0.15" && git push
```

脚本从应用 Release 下载 APK，验证来源 SHA-256，先上传公开草稿并核对大小与 SHA，再发布和写站点元数据。
同版本替换不同 APK 必须显式 `--replace`；正常新版本不重写旧标签。站点 `main` 仅保存源码，推送后在远端检查、构建，把同一份验证后的产物增量提交到 `gh-pages`。
Pages 来源保持 Deploy from a branch → gh-pages → /。工作流使用内置 GITHUB_TOKEN 显式请求并验证 Pages 构建；不需要个人令牌，不本地重复构建，也不强推分支。
`npm run deploy` 只用于手动触发远端流程；发布作业失败时可单独重试，复用已验证的构建产物。

发布完成必须验证：版本号/证书、公开下载 APK 的 SHA、在线下载页哈希和更新说明一致，不能只把 CI 绿色当作网站已经更新。

修订包允许 `v1.0.15-r1` 格式：标签、文件名、网站版本使用修订号，应用显示版本取 `-r` 前的三段版本；versionCode继续递增。每个修订建立新tag，禁止覆盖旧tag或旧APK。
