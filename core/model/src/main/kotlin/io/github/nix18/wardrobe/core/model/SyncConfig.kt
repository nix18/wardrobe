package io.github.nix18.wardrobe.core.model

import kotlinx.serialization.Serializable

enum class SyncBackendType(val label: String) {
    NONE("关闭"),
    WEBDAV("WebDAV"),
    FTP("FTP / FTPS"),
    /** 登录 Google 账号授权，数据放在云端硬盘的应用专属文件夹 */
    GOOGLE_DRIVE("谷歌云盘"),
}

/** 云同步配置（预留扩展：新增后端只需增加枚举值与 RemoteStorage 实现） */
@Serializable
data class SyncConfig(
    val type: SyncBackendType = SyncBackendType.NONE,
    /** WebDAV: 完整 URL，如 https://dav.jianguoyun.com/dav/ ；FTP: 主机名；谷歌云盘不使用 */
    val url: String = "",
    val port: Int? = null,
    val username: String = "",
    val password: String = "",
    /** 远端根目录 */
    val remoteDir: String = "wardrobe",
    /** FTP 是否使用显式 TLS（FTPS） */
    val useTls: Boolean = false,
    /** 谷歌云盘：已授权的 Google 账号邮箱，空表示未登录 */
    val googleAccount: String = "",
) {
    /** 是否已配置好可以同步（谷歌云盘需要先登录） */
    val isReady: Boolean
        get() = when (type) {
            SyncBackendType.NONE -> false
            SyncBackendType.GOOGLE_DRIVE -> googleAccount.isNotBlank()
            else -> true
        }
}
