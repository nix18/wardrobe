plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
}

/**
 * versionCode 取 git 提交数：每次提交自动增加，新构建总能覆盖安装旧构建。
 * CI 需要拉取完整历史（actions/checkout 的 fetch-depth: 0），取不到时退回 1。
 */
val gitCommitCount: Int = runCatching {
    providers.exec {
        commandLine("git", "rev-list", "--count", "HEAD")
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().toInt()
}.getOrDefault(1)

/** 运行界面截图测试：./gradlew :app:testDebugUnitTest -Pscreenshots */
val screenshots: Boolean = providers.gradleProperty("screenshots").isPresent

/** 版本名：发布时由标签指定（./gradlew :app:assembleRelease -PappVersion=1.0.0），平时为 0.2.<提交数> */
val rawAppVersion: String? = providers.gradleProperty("appVersion").orNull
val appVersion: String = rawAppVersion?.substringBefore("-r") ?: "0.2.$gitCommitCount"
val releaseVersionTag: String = rawAppVersion ?: appVersion
val autoUpdateSupported: Boolean = rawAppVersion != null

/**
 * 发布签名，从环境变量读取（CI 里来自仓库 Secrets，见 .github/workflows/release.yml）：
 * RELEASE_STORE_FILE 密钥库路径，RELEASE_STORE_PASSWORD 密码，RELEASE_KEY_ALIAS 密钥别名（默认 wardrobe），
 * RELEASE_KEY_PASSWORD 密钥密码（默认与密钥库密码相同，PKCS12 密钥库两者必须相同）。
 */
val releaseStoreFile: String? = providers.environmentVariable("RELEASE_STORE_FILE").orNull
val releaseStorePassword: String? = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull

base {
    // APK 文件名带上版本，便于区分不同构建：wardrobe-0.2.15-debug.apk、wardrobe-1.0.0-release.apk
    archivesName = "wardrobe-$appVersion"
}

android {
    namespace = "io.github.nix18.wardrobe"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "io.github.nix18.wardrobe"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = gitCommitCount
        versionName = appVersion
        buildConfigField("String", "RELEASE_VERSION", "\"$releaseVersionTag\"")
        buildConfigField("boolean", "AUTO_UPDATE_SUPPORTED", "false")
        testInstrumentationRunner = "io.github.nix18.wardrobe.pose.PoseProbe"
    }

    signingConfigs {
        // 固定的调试签名（随仓库提交）。否则每台机器、每次 CI 都会生成新的调试密钥，签名不同的新包无法覆盖安装。
        // 只用于 debug 包与流畅版；正式发布用下面的发布签名。
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (releaseStoreFile != null && releaseStorePassword != null) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = releaseStorePassword
                keyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull ?: "wardrobe"
                keyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull ?: releaseStorePassword
            }
        }
        // 同时带 v1（JAR）签名：minSdk ≥ 24 时 AGP 默认只签 v2，系统本身能装，但部分手机的安装器或安全扫描
        // 先找 META-INF 里的签名文件，找不到就报“安装包内没有签名文件”（v1.0.9 及之前的正式版都只有 v2）
        configureEach {
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("boolean", "AUTO_UPDATE_SUPPORTED", autoUpdateSupported.toString())
            // 没有配置发布签名时（本地构建、CI 的发布版检查）退回调试签名，只用来验证 R8 处理后的包能否正常运行，
            // 不能对外分发：发布流程会检查签名不是调试密钥
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
        // 流畅版：与调试包同包名、同签名（可直接覆盖安装，数据保留），但不可调试。
        // 可调试的包不会使用 Compose 自带的基线配置文件、运行时优化也受限，滑动和转场明显更卡；日常使用装这个。
        // 暂不开启 R8 混淆，避免反射与序列化在未经真机验证时出问题。
        create("preview") {
            initWith(getByName("release"))
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = false
            buildConfigField("boolean", "AUTO_UPDATE_SUPPORTED", "false")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-preview"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric 渲染界面截图需要应用资源
            isIncludeAndroidResources = true
            all { test ->
                // Robolectric（界面截图、数据库迁移测试）在 JDK 17+ 上要反射访问 FileDescriptor 的内部实现
                test.jvmArgs(
                    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.base/java.io=ALL-UNNAMED",
                )
                // 界面截图（ui/screenshots）只在 -Pscreenshots 时运行，见 .github/workflows/ci.yml 的 screenshots 任务
                if (screenshots) {
                    val locale = providers.gradleProperty("screenshotLocale").orNull
                    val directory = if (locale == null) "screens" else "screens/$locale"
                    test.systemProperty("screenshotDir", layout.buildDirectory.dir(directory).get().asFile.absolutePath)
                    if (locale != null) test.systemProperty("screenshotLocale", locale)
                    test.testLogging {
                        events("failed")
                        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
                    }
                } else {
                    test.exclude("**/screenshots/**")
                }
            }
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "/META-INF/LICENSE*",
                "/META-INF/NOTICE*",
            )
        }
    }
}

kotlin {
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "kotlinx.coroutines.ExperimentalCoroutinesApi",
        )
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:ai"))
    implementation(project(":core:vector"))
    implementation(project(":core:domain"))
    implementation(project(":core:sync"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.exifinterface)

    implementation(libs.coil.compose)
    implementation(libs.kyant.backdrop)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.play.services.auth)
    implementation(libs.mlkit.pose.accurate)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
