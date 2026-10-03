package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

enum class SyncBackendType(val label: String) {
    NONE("关闭"),
    WEBDAV("WebDAV"),
    FTP("FTP / FTPS"),
}

/** 云同步配置（预留扩展：新增后端只需增加枚举值与 RemoteStorage 实现） */
@Serializable
data class SyncConfig(
    val type: SyncBackendType = SyncBackendType.NONE,
    /** WebDAV: 完整 URL，如 https://dav.jianguoyun.com/dav/ ；FTP: 主机名 */
    val url: String = "",
    val port: Int? = null,
    val username: String = "",
    val password: String = "",
    /** 远端根目录 */
    val remoteDir: String = "wardrobe",
    /** FTP 是否使用显式 TLS（FTPS） */
    val useTls: Boolean = false,
)
