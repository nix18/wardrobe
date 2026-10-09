package io.github.nix18.wardrobe.core.sync

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.net.ftp.FTP
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPReply
import org.apache.commons.net.ftp.FTPSClient
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * FTP / FTPS（显式 TLS）存储，基于 Apache Commons Net。
 * FTPClient 不是线程安全的，所有操作通过互斥锁串行执行；连接在首次使用时建立并复用。
 * FTP 没有 ETag，乐观锁参数被忽略（个人单设备/低频多设备使用足够）。
 */
class FtpStorage(
    private val host: String,
    private val port: Int = 21,
    private val username: String,
    private val password: String,
    private val useTls: Boolean,
    rootDir: String,
) : RemoteStorage {

    private val root = "/" + RemotePaths.join(rootDir)
    private val mutex = Mutex()
    private var client: FTPClient? = null

    private fun abs(path: String): String = "/" + RemotePaths.join(root, path)

    private suspend fun <T> withClient(block: (FTPClient) -> T): T = mutex.withLock {
        withContext(Dispatchers.IO) {
            val c = connected()
            try {
                block(c)
            } catch (e: IOException) {
                disconnectQuietly()
                throw SyncException("FTP 操作失败：${e.message}", e)
            }
        }
    }

    private fun connected(): FTPClient {
        client?.let { if (it.isConnected) return it }
        val c = if (useTls) FTPSClient(false) else FTPClient()
        c.controlEncoding = "UTF-8"
        c.connectTimeout = 15_000
        c.defaultTimeout = 30_000
        try {
            c.connect(host, port)
            if (!FTPReply.isPositiveCompletion(c.replyCode)) {
                throw SyncException("FTP 服务器拒绝连接：${c.replyString?.trim()}")
            }
            if (!c.login(username.ifEmpty { "anonymous" }, password)) {
                throw SyncException("FTP 登录失败，请检查用户名和密码")
            }
            if (c is FTPSClient) {
                c.execPBSZ(0)
                c.execPROT("P")
            }
            c.enterLocalPassiveMode()
            c.setFileType(FTP.BINARY_FILE_TYPE)
        } catch (e: IOException) {
            runCatching { c.disconnect() }
            throw SyncException("无法连接 FTP 服务器 $host:$port：${e.message}", e)
        }
        client = c
        return c
    }

    private fun disconnectQuietly() {
        client?.let { c ->
            runCatching { if (c.isConnected) c.logout() }
            runCatching { c.disconnect() }
        }
        client = null
    }

    override suspend fun testConnection() {
        withClient { }
        ensureDir("")
    }

    override suspend fun list(dir: String): List<RemoteFile> = withClient { c ->
        c.listFiles(abs(dir)).orEmpty()
            .filter { it != null && it.name != "." && it.name != ".." }
            .map { f ->
                RemoteFile(
                    path = RemotePaths.join(dir, f.name),
                    isDirectory = f.isDirectory,
                    size = f.size,
                    lastModified = f.timestamp?.timeInMillis,
                )
            }
    }

    override suspend fun read(path: String): RemoteContent? = withClient { c ->
        val out = ByteArrayOutputStream()
        if (c.retrieveFile(abs(path), out)) {
            RemoteContent(out.toByteArray(), null)
        } else if (c.replyCode == FTPReply.FILE_UNAVAILABLE || c.replyCode == FTPReply.ACTION_ABORTED) {
            null
        } else {
            throw SyncException("FTP 下载失败：${c.replyString?.trim()}")
        }
    }

    override suspend fun write(path: String, bytes: ByteArray, ifMatch: String?) = withClient { c ->
        if (!c.storeFile(abs(path), ByteArrayInputStream(bytes))) {
            throw SyncException("FTP 上传失败：${c.replyString?.trim()}")
        }
    }

    override suspend fun delete(path: String) = withClient { c ->
        c.deleteFile(abs(path))
        Unit
    }

    override suspend fun ensureDir(dir: String) = withClient { c ->
        var current = ""
        RemotePaths.segments(abs(dir)).forEach { segment ->
            current += "/$segment"
            if (!c.changeWorkingDirectory(current)) {
                if (!c.makeDirectory(current)) {
                    throw SyncException("FTP 创建目录失败：$current ${c.replyString?.trim()}")
                }
            }
        }
        c.changeWorkingDirectory("/")
        Unit
    }

    override fun close() {
        disconnectQuietly()
    }
}
