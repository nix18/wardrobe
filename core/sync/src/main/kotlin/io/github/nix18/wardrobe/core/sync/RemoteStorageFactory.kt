package io.github.nix18.wardrobe.core.sync

import io.github.nix18.wardrobe.core.model.SyncBackendType
import io.github.nix18.wardrobe.core.model.SyncConfig
import okhttp3.OkHttpClient

/** 根据配置创建远端存储。新增后端时在这里注册 */
object RemoteStorageFactory {

    fun create(config: SyncConfig, httpClient: OkHttpClient): RemoteStorage = when (config.type) {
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
        SyncBackendType.NONE -> throw SyncException("尚未启用云同步")
    }
}
