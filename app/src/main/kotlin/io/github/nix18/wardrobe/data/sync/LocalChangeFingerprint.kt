package io.github.nix18.wardrobe.data.sync

import io.github.nix18.wardrobe.data.db.SyncStampDao
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本地可同步数据的指纹：各表的行数与时间戳之和 + 各同步设置项的修改时间。
 * 与上次同步成功时的指纹不同，说明之后有新的改动需要上传。
 */
@Singleton
class LocalChangeFingerprint @Inject constructor(
    private val dao: SyncStampDao,
    private val settings: SettingsRepository,
) {
    val changes: Flow<String> = combine(dao.observe(), settings.syncStamps) { tables, stamps ->
        tables.joinToString(";") { "${it.n},${it.updatedSum},${it.deletedSum}" } + "|" +
            stamps.toSortedMap().entries.joinToString(",") { "${it.key}=${it.value}" }
    }.distinctUntilChanged()

    suspend fun current(): String = changes.first()
}
