package io.github.nix18.wardrobe.data

import android.util.Log
import io.github.nix18.wardrobe.data.repo.BodyProfileRepository
import io.github.nix18.wardrobe.data.repo.GarmentRepository
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.sync.AutoSyncTrigger
import io.github.nix18.wardrobe.data.sync.RoomSyncSource
import io.github.nix18.wardrobe.data.tasks.GenerationKeeper
import io.github.nix18.wardrobe.data.update.AppUpdateManager
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import io.github.nix18.wardrobe.di.ApplicationScope
import io.github.nix18.wardrobe.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** 应用启动时的初始化：写入默认数据、恢复后台任务、生图保活、维护索引 */
@Singleton
class AppInitializer @Inject constructor(
    private val taxonomy: TaxonomyRepository,
    private val bodies: BodyProfileRepository,
    private val database: AppDatabase,
    private val images: ImageStore,
    private val garments: GarmentRepository,
    private val vectorIndex: VectorIndexManager,
    private val settings: SettingsRepository,
    private val scheduler: WorkScheduler,
    private val autoSync: AutoSyncTrigger,
    private val syncSource: RoomSyncSource,
    private val generation: GenerationKeeper,
    private val updateManager: AppUpdateManager,
    @param:ApplicationScope private val scope: CoroutineScope,
) {
    /** 在 Application.onCreate（主线程）中调用 */
    @OptIn(FlowPreview::class)
    fun start() {
        autoSync.start()
        generation.start()
        scope.launch {
            runCatching {
                taxonomy.seedDefaultsIfEmpty()
                bodies.seedDefaultsIfEmpty()
                garments.refreshSearchText()
                garments.requeueInterrupted()
                scheduler.enqueuePendingAnalysis()
                val s = settings.current()
                scheduler.schedulePeriodicSync(s.autoSync && s.sync.isReady)
            }.onFailure { Log.e(TAG, "init failed", it) }

            // 分类改名/删除后，刷新检索文本并增量更新向量
            launch {
                taxonomy.changes.debounce(800).collect {
                    runCatching {
                        garments.refreshSearchText()
                        vectorIndex.reconcile()
                    }.onFailure { Log.w(TAG, "refresh after taxonomy change failed", it) }
                }
            }

            // 低优先级维护：检查原图存在性并补齐缺失的缩略图、清理孤立图片、对齐向量索引
            delay(5_000)
            runCatching {
                val audit = syncSource.ensureThumbnails()
                if (audit.missingOriginals.isNotEmpty()) {
                    Log.w(
                        TAG,
                        "Startup image audit: ${audit.missingOriginals.size} original image files missing on disk (sample: ${audit.missingOriginals.take(5).joinToString()})",
                    )
                }
                images.cleanupUnreferenced(database.imageReferenceDao().all())
                updateManager.cleanupInstalledOrOrphanedApks()
                vectorIndex.reconcile()
            }.onFailure { Log.w(TAG, "maintenance failed", it) }
        }
    }

    private companion object {
        const val TAG = "AppInitializer"
    }
}
