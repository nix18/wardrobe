pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Wardrobe"

include(":app")

// 纯 Kotlin/JVM 模块：不依赖 Android SDK，可独立编译与单元测试
include(":core:model")
include(":core:ai")
include(":core:vector")
include(":core:domain")
include(":core:sync")
