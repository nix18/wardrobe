package io.github.nix18.wardrobe.core.sync

import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.SyncConfig
import okhttp3.OkHttpClient

/** 根据配置创建远端存储。新增后端时在这里注册 */
object RemoteStorageFactory {

    /** @param googleTokens 谷歌云盘的访问令牌来源（应用层的 Google 授权） */
    fun create(config: SyncConfig, httpClient: OkHttpClient, googleTokens: AccessTokenProvider? = null): RemoteStorage = when (config.type) {
        SyncBackendType.WEBDAV -> WebDavStorage(
            baseUrl = config.url,
            rootDir = config.remoteDir,
            username = config.username,
            password = config.password,
            httpClient = httpClient,
        )
        SyncBackendType.FTP -> {
            val host = config.url.trim()
                .removePrefix("ftps://").removePrefix("ftp://")
                .substringBefore('/')
                .substringBefore(':')
            if (host.isBlank()) throw SyncException("请填写 FTP 服务器地址")
            FtpStorage(
                host = host,
                port = config.port ?: 21,
                username = config.username,
                password = config.password,
                useTls = config.useTls,
                rootDir = config.remoteDir,
            )
        }
        SyncBackendType.GOOGLE_DRIVE -> {
            if (googleTokens == null || config.googleAccount.isBlank()) throw SyncException("尚未登录 Google 账号")
            GoogleDriveStorage(googleTokens, GoogleDriveStorage.ROOT_DIR, httpClient)
        }
        SyncBackendType.NONE -> throw SyncException("尚未启用云同步")
    }
}
