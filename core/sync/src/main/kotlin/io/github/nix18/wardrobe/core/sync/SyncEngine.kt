package io.github.nix18.wardrobe.core.sync

/**
 * 本地数据源，由应用层实现（数据库 + 图片文件）。
 * blob 名称必须是扁平的文件名（不含 `/`），例如图片 id + 扩展名。
 */
interface SyncLocalSource {
    suspend fun exportRecords(): List<SyncRecord>

    /** 把合并后胜出的记录写入本地（包括墓碑） */
    suspend fun applyRecords(records: List<SyncRecord>)

    /** 本地已有的 blob */
    suspend fun localBlobNames(): Set<String>

    /** 记录中引用到的 blob（已删除的记录不需要） */
    fun referencedBlobNames(records: List<SyncRecord>): Set<String>

    suspend fun readBlob(name: String): ByteArray?

    suspend fun writeBlob(name: String, bytes: ByteArray)
}

data class SyncReport(
    val pulledRecords: Int,
    val pushedSnapshot: Boolean,
    val uploadedBlobs: Int,
    val downloadedBlobs: Int,
    val totalRecords: Int,
    val durationMs: Long,
)

sealed interface SyncProgress {
    data object Connecting : SyncProgress
    data object Merging : SyncProgress
    data class TransferringBlobs(val done: Int, val total: Int) : SyncProgress
    data object Uploading : SyncProgress
}

/**
 * 同步引擎：远端只有一个 snapshot.json（全部记录）+ blobs/ 目录（图片原图）。
 *
 * 流程：拉取远端快照 → 与本地记录 LWW 合并 → 写回本地 → 双向补齐图片 → 必要时上传新快照。
 * 上传快照时带上读取时的 ETag（WebDAV 支持），若期间被其他设备改写则重新合并（最多 [maxAttempts] 次）。
 */
class SyncEngine(
    private val storage: RemoteStorage,
    private val local: SyncLocalSource,
    private val deviceId: String,
    private val clock: () -> Long = System::currentTimeMillis,
    private val maxAttempts: Int = 3,
) {

    suspend fun sync(onProgress: (SyncProgress) -> Unit = {}): SyncReport {
        val start = clock()
        onProgress(SyncProgress.Connecting)
        storage.ensureDir(SyncSnapshot.BLOB_DIR)

        var attempt = 0
        while (true) {
            attempt++
            val remote = storage.read(SyncSnapshot.FILE_NAME)
            val remoteSnapshot = remote?.let {
                runCatching { SyncSnapshot.decode(it.bytes) }.getOrElse { e ->
                    throw SyncException("远端 snapshot.json 无法解析，可能由更新版本的应用写入", e)
                }
            }
            if (remoteSnapshot != null && remoteSnapshot.schemaVersion > SyncSnapshot.SCHEMA_VERSION) {
                throw SyncException("远端数据格式版本 ${remoteSnapshot.schemaVersion} 高于当前应用，请先升级应用")
            }

            onProgress(SyncProgress.Merging)
            val result = SnapshotMerger.merge(local.exportRecords(), remoteSnapshot?.records.orEmpty(), clock())
            if (result.toApplyLocally.isNotEmpty()) local.applyRecords(result.toApplyLocally)

            val (uploaded, downloaded) = syncBlobs(result.merged, onProgress)

            var pushed = false
            if (result.remoteNeedsUpdate || remoteSnapshot == null) {
                onProgress(SyncProgress.Uploading)
                val snapshot = SyncSnapshot(generatedAt = clock(), deviceId = deviceId, records = result.merged)
                try {
                    storage.write(SyncSnapshot.FILE_NAME, SyncSnapshot.encode(snapshot), ifMatch = remote?.etag)
                    pushed = true
                } catch (e: RemoteConflictException) {
                    if (attempt >= maxAttempts) throw SyncException("远端数据频繁变化，请稍后重试", e)
                    continue
                }
            }
            return SyncReport(
                pulledRecords = result.toApplyLocally.size,
                pushedSnapshot = pushed,
                uploadedBlobs = uploaded,
                downloadedBlobs = downloaded,
                totalRecords = result.merged.size,
                durationMs = clock() - start,
            )
        }
    }

    private suspend fun syncBlobs(records: List<SyncRecord>, onProgress: (SyncProgress) -> Unit): Pair<Int, Int> {
        val referenced = local.referencedBlobNames(records)
        if (referenced.isEmpty()) return 0 to 0
        val remoteBlobs = storage.list(SyncSnapshot.BLOB_DIR).filter { !it.isDirectory }.map { it.name }.toSet()
        val localBlobs = local.localBlobNames()
        val toUpload = referenced.filter { it in localBlobs && it !in remoteBlobs }
        val toDownload = referenced.filter { it in remoteBlobs && it !in localBlobs }
        val total = toUpload.size + toDownload.size
        var done = 0
        if (total > 0) onProgress(SyncProgress.TransferringBlobs(0, total))
        var uploaded = 0
        var downloaded = 0
        toUpload.forEach { name ->
            local.readBlob(name)?.let {
                storage.write(RemotePaths.join(SyncSnapshot.BLOB_DIR, name), it)
                uploaded++
            }
            onProgress(SyncProgress.TransferringBlobs(++done, total))
        }
        toDownload.forEach { name ->
            storage.read(RemotePaths.join(SyncSnapshot.BLOB_DIR, name))?.let {
                local.writeBlob(name, it.bytes)
                downloaded++
            }
            onProgress(SyncProgress.TransferringBlobs(++done, total))
        }
        return uploaded to downloaded
    }
}
