package io.github.nix18.wardrobe.core.sync

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * 一条可同步记录。[payload] 是实体本身的 JSON（由应用层序列化），
 * 引擎只关心 [type] + [id] 作为主键、[updatedAt]/[deletedAt] 作为合并依据。
 */
@Serializable
data class SyncRecord(
    val type: String,
    val id: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val payload: JsonElement,
) {
    val key: String get() = "$type/$id"
}

/** 远端 snapshot.json 的内容 */
@Serializable
data class SyncSnapshot(
    val schemaVersion: Int = SCHEMA_VERSION,
    val generatedAt: Long,
    val deviceId: String,
    val records: List<SyncRecord>,
) {
    companion object {
        const val SCHEMA_VERSION = 1
        const val FILE_NAME = "snapshot.json"
        const val BLOB_DIR = "blobs"

        val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }

        fun decode(bytes: ByteArray): SyncSnapshot = json.decodeFromString(serializer(), bytes.decodeToString())

        fun encode(snapshot: SyncSnapshot): ByteArray = json.encodeToString(serializer(), snapshot).encodeToByteArray()
    }
}

/**
 * 记录级“最后写入者获胜”(LWW) 合并：
 * - 同一 key 取 updatedAt 较大的版本；时间相同则删除优先（避免删除被复活），再按 payload 文本比较保证结果确定；
 * - 超过 [tombstoneTtlMs] 的墓碑从合并结果中清理（两端都已同步过足够久）。
 */
object SnapshotMerger {

    data class Result(
        val merged: List<SyncRecord>,
        /** 需要写入本地数据库的记录（远端更新或本地缺失） */
        val toApplyLocally: List<SyncRecord>,
        /** 合并结果与远端不同，需要上传 */
        val remoteNeedsUpdate: Boolean,
    )

    fun merge(
        local: List<SyncRecord>,
        remote: List<SyncRecord>,
        now: Long,
        tombstoneTtlMs: Long = 90L * 24 * 3600 * 1000,
    ): Result {
        val localMap = local.associateBy { it.key }
        val remoteMap = remote.associateBy { it.key }
        val merged = LinkedHashMap<String, SyncRecord>()
        val toApply = mutableListOf<SyncRecord>()
        var remoteNeedsUpdate = false

        (localMap.keys + remoteMap.keys).forEach { key ->
            val l = localMap[key]
            val r = remoteMap[key]
            val winner = when {
                l == null -> r!!
                r == null -> l
                else -> pick(l, r)
            }
            if (winner.deletedAt != null && now - winner.deletedAt > tombstoneTtlMs) {
                // 过期墓碑：不再传播，但若远端仍有则需要更新远端
                if (r != null) remoteNeedsUpdate = true
                return@forEach
            }
            merged[key] = winner
            if (l == null || (winner !== l && winner != l)) toApply += winner
            if (r == null || (winner !== r && winner != r)) remoteNeedsUpdate = true
        }
        return Result(merged.values.toList(), toApply, remoteNeedsUpdate)
    }

    private fun pick(a: SyncRecord, b: SyncRecord): SyncRecord {
        if (a.updatedAt != b.updatedAt) return if (a.updatedAt > b.updatedAt) a else b
        val aDeleted = a.deletedAt != null
        val bDeleted = b.deletedAt != null
        if (aDeleted != bDeleted) return if (aDeleted) a else b
        return if (a.payload.toString() >= b.payload.toString()) a else b
    }
}
