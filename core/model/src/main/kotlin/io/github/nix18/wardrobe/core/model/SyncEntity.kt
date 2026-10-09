package io.github.nix18.wardrobe.core.model

import java.util.UUID

/**
 * 所有需要（未来）云同步的实体都实现该接口。
 *
 * 约定：
 * - [id] 使用 UUID 字符串，跨设备全局唯一，避免自增主键在合并时冲突；
 * - [updatedAt] 每次修改都要刷新（毫秒时间戳），用于“最后写入者获胜”(LWW) 合并；
 * - [deletedAt] 软删除（墓碑），非空表示已删除。同步时墓碑也要传播，否则删除会被“复活”。
 */
interface SyncEntity {
    val id: String
    val updatedAt: Long
    val deletedAt: Long?

    val isDeleted: Boolean get() = deletedAt != null
}

object Ids {
    fun newId(): String = UUID.randomUUID().toString()
}
