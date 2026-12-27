package io.github.nix18.wardrobe.data.sync

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.core.sync.SnapshotMerger
import io.github.nix18.wardrobe.core.sync.SyncSnapshot
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import io.github.nix18.wardrobe.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class BackupSummary(
    val records: Int,
    val images: Int,
    val missingImages: Int = 0,
)

/**
 * 本地备份（zip）：与云同步使用同一份数据格式（snapshot.json + blobs/），
 * 因此恢复时同样按记录合并，不会覆盖本机更新的数据。
 *
 * 导入、导出在应用级作用域中执行，调用方被取消（离开页面）时仍会做完：恢复到一半中断时，
 * 衣物记录已经写入、缩略图却还没生成，列表里的图片会一直是空白。同一时间只执行一个。
 */
@Singleton
class BackupManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val source: RoomSyncSource,
    private val settings: SettingsRepository,
    private val vectorIndex: VectorIndexManager,
    @param:ApplicationScope private val scope: CoroutineScope,
) {
    private val mutex = Mutex()

    private suspend fun <T> detached(block: suspend () -> T): T =
        scope.async(Dispatchers.IO) { mutex.withLock { block() } }.await()

    suspend fun export(target: Uri): BackupSummary = detached {
        val records = source.exportRecords()
        val snapshot = SyncSnapshot(generatedAt = System.currentTimeMillis(), deviceId = settings.deviceId(), records = records)
        val referenced = source.referencedBlobNames(records)
        val localBlobs = source.localBlobNames()
        val missingBlobs = mutableListOf<String>()
        var exportedImages = 0
        val out = context.contentResolver.openOutputStream(target) ?: throw IOException("无法写入备份文件")
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(SyncSnapshot.FILE_NAME))
            zip.write(SyncSnapshot.encode(snapshot))
            zip.closeEntry()
            referenced.forEach { name ->
                if (name !in localBlobs) {
                    missingBlobs += name
                    return@forEach
                }
                val bytes = source.readBlob(name)
                if (bytes == null) {
                    missingBlobs += name
                    return@forEach
                }
                zip.putNextEntry(ZipEntry("${SyncSnapshot.BLOB_DIR}/$name"))
                zip.write(bytes)
                zip.closeEntry()
                exportedImages++
            }
        }
        if (missingBlobs.isNotEmpty()) {
            Log.w(TAG, "Backup export skipped ${missingBlobs.size} missing image blobs: ${missingBlobs.take(10).joinToString()}")
        }
        BackupSummary(records = records.size, images = exportedImages, missingImages = missingBlobs.size)
    }

    suspend fun import(sourceUri: Uri): BackupSummary = detached {
        var snapshot: SyncSnapshot? = null
        val writtenBlobs = mutableSetOf<String>()
        val localBlobs = source.localBlobNames()
        val input = context.contentResolver.openInputStream(sourceUri) ?: throw IOException("无法读取备份文件")
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name
                when {
                    name == SyncSnapshot.FILE_NAME -> snapshot = SyncSnapshot.decode(zip.readBytes())
                    name.startsWith("${SyncSnapshot.BLOB_DIR}/") && !entry.isDirectory -> {
                        val blob = name.removePrefix("${SyncSnapshot.BLOB_DIR}/")
                        if ('/' !in blob && blob !in localBlobs) {
                            source.writeBlob(blob, zip.readBytes())
                            writtenBlobs += blob
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        val backup = snapshot ?: throw IOException("备份文件中缺少 ${SyncSnapshot.FILE_NAME}")
        val merge = SnapshotMerger.merge(source.exportRecords(), backup.records, System.currentTimeMillis())
        if (merge.toApplyLocally.isNotEmpty()) source.applyRecords(merge.toApplyLocally)
        source.ensureThumbnails()
        vectorIndex.reconcile()
        // 以应用记录后的真实磁盘文件与合并后的活跃记录对比，避免把本机已删除的墓碑记录误报为缺失图片
        val postBlobs = source.localBlobNames()
        val missingBlobs = source.referencedBlobNames(merge.merged).filter { it !in postBlobs }
        if (missingBlobs.isNotEmpty()) {
            Log.w(TAG, "Backup import finished with ${missingBlobs.size} missing image blobs: ${missingBlobs.take(10).joinToString()}")
        }
        BackupSummary(records = merge.toApplyLocally.size, images = writtenBlobs.size, missingImages = missingBlobs.size)
    }

    private companion object {
        const val TAG = "BackupManager"
    }
}
