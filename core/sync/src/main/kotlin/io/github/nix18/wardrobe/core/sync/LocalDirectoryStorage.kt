package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * 本地目录作为“远端”。用于测试，也可用于同步到一个被其他网盘客户端托管的文件夹。
 * ETag 使用文件内容的 SHA-1，以支持乐观锁校验。
 */
class LocalDirectoryStorage(private val root: File) : RemoteStorage {

    private fun file(path: String): File {
        val f = File(root, RemotePaths.join(path)).canonicalFile
        if (!f.path.startsWith(root.canonicalPath)) throw SyncException("非法路径：$path")
        return f
    }

    override suspend fun testConnection() = withContext(Dispatchers.IO) {
        if (!root.exists() && !root.mkdirs()) throw SyncException("无法创建目录 ${root.path}")
        if (!root.canWrite()) throw SyncException("目录不可写 ${root.path}")
    }

    override suspend fun list(dir: String): List<RemoteFile> = withContext(Dispatchers.IO) {
        val d = file(dir)
        d.listFiles().orEmpty().map {
            RemoteFile(RemotePaths.join(dir, it.name), it.isDirectory, it.length(), it.lastModified(), null)
        }
    }

    override suspend fun read(path: String): RemoteContent? = withContext(Dispatchers.IO) {
        val f = file(path)
        if (!f.isFile) null else f.readBytes().let { RemoteContent(it, sha1(it)) }
    }

    override suspend fun write(path: String, bytes: ByteArray, ifMatch: String?) = withContext(Dispatchers.IO) {
        val f = file(path)
        if (ifMatch != null && f.isFile && sha1(f.readBytes()) != ifMatch) {
            throw RemoteConflictException("$path 已被修改")
        }
        f.parentFile?.mkdirs()
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(f)) {
            f.writeBytes(bytes)
            tmp.delete()
        }
    }

    override suspend fun delete(path: String) {
        withContext(Dispatchers.IO) { file(path).delete() }
    }

    override suspend fun ensureDir(dir: String) {
        withContext(Dispatchers.IO) { file(dir).mkdirs() }
    }

    private fun sha1(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }
}
