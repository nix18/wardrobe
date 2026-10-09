package io.github.nix18.wardrobe.core.sync

import java.io.Closeable

data class RemoteFile(
    /** 相对于同步根目录的路径，如 blobs/abc.jpg */
    val path: String,
    val isDirectory: Boolean,
    val size: Long = -1,
    val lastModified: Long? = null,
    val etag: String? = null,
) {
    val name: String get() = path.trimEnd('/').substringAfterLast('/')
}

class SyncException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** 写入时远端已被其他设备修改（乐观锁冲突），调用方应重新拉取合并 */
class RemoteConflictException(message: String) : Exception(message)

/**
 * 远端存储抽象。路径均为相对同步根目录的路径，使用 `/` 分隔。
 *
 * 新增一种云同步方式（如 S3、阿里云盘、SMB）只需实现该接口，同步引擎与数据格式无需改动。
 */
interface RemoteStorage : Closeable {

    /** 校验地址与账号是否可用，失败抛出 [SyncException] */
    suspend fun testConnection()

    /** 列出目录下的文件（不递归）；目录不存在时返回空列表 */
    suspend fun list(dir: String): List<RemoteFile>

    /** 读取文件；不存在返回 null */
    suspend fun read(path: String): RemoteContent?

    /**
     * 写入文件（父目录需已存在）。
     * [ifMatch] 非空时进行乐观锁校验（支持的后端在不匹配时抛出 [RemoteConflictException]）。
     */
    suspend fun write(path: String, bytes: ByteArray, ifMatch: String? = null)

    suspend fun delete(path: String)

    /** 递归创建目录（已存在时不报错） */
    suspend fun ensureDir(dir: String)

    override fun close() {}
}

class RemoteContent(val bytes: ByteArray, val etag: String?)

internal object RemotePaths {
    fun join(vararg parts: String): String =
        parts.flatMap { it.split('/') }.filter { it.isNotEmpty() && it != "." }.joinToString("/")

    fun segments(path: String): List<String> = path.split('/').filter { it.isNotEmpty() }
}
