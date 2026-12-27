package io.github.nix18.wardrobe.data.sync

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.GarmentImage
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.toEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import io.github.nix18.wardrobe.data.repo.AiProviderRepository
import io.github.nix18.wardrobe.data.repo.TaxonomyRepository
import io.github.nix18.wardrobe.data.security.SecretCipher
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import io.github.nix18.wardrobe.data.vector.VectorIndexManager
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class BackupManagerMissingBlobTest {

    @Test
    fun `export and import report missing blobs accurately without false positives on local tombstones`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val zipFile = File(context.cacheDir, "backup-missing-test-${System.nanoTime()}.zip")
        val images = ImageStore(context)
        try {
            val cipher = SecretCipher()
            val settings = SettingsRepository(context, cipher)
            val taxonomy = TaxonomyRepository(db, db.taxonomyDao(), db.garmentDao())
            val providers = AiProviderRepository(db.aiProviderDao(), cipher, settings)
            val fingerprint = LocalChangeFingerprint(db.syncStampDao(), settings)
            val source = RoomSyncSource(
                db = db,
                garmentDao = db.garmentDao(),
                taxonomyDao = db.taxonomyDao(),
                bodyDao = db.bodyProfileDao(),
                outfitDao = db.outfitDao(),
                imageStore = images,
                taxonomy = taxonomy,
                providerDao = db.aiProviderDao(),
                promptDao = db.promptOverrideDao(),
                poseDao = db.poseTemplateDao(),
                backgroundDao = db.backgroundDao(),
                settings = settings,
                fingerprint = fingerprint,
            )
            val vectorIndex = VectorIndexManager(
                garmentDao = db.garmentDao(),
                vectorDao = db.vectorDao(),
                taxonomy = taxonomy,
                settings = settings,
                providers = providers,
                http = OkHttpClient(),
                scope = scope,
            )
            val backupManager = BackupManager(context, source, settings, vectorIndex, scope)

            val now = 1_700_000_000_000L
            db.garmentDao().upsert(
                Garment(
                    id = "g1",
                    name = "白衬衫",
                    createdAt = now,
                    updatedAt = now,
                    deletedAt = null,
                ).toEntity(""),
            )
            // 一张原图存在、一张原图缺失
            val presentPath = "images/present_test_blob.jpg"
            val missingPath = "images/missing_test_blob.jpg"
            images.writeBytes(presentPath, byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
            images.file(missingPath).delete()

            db.garmentDao().upsertImages(
                listOf(
                    GarmentImage(
                        id = "img-present",
                        garmentId = "g1",
                        fileName = presentPath,
                        thumbName = "thumbs/present_test_blob.jpg",
                        width = 100,
                        height = 100,
                        sortOrder = 0,
                        createdAt = now,
                        updatedAt = now,
                        deletedAt = null,
                    ).toEntity(),
                    GarmentImage(
                        id = "img-missing",
                        garmentId = "g1",
                        fileName = missingPath,
                        thumbName = "thumbs/missing_test_blob.jpg",
                        width = 100,
                        height = 100,
                        sortOrder = 1,
                        createdAt = now,
                        updatedAt = now,
                        deletedAt = null,
                    ).toEntity(),
                ),
            )

            // 1. ensureThumbnails 应检测出 1 张缺失原图
            val audit = source.ensureThumbnails()
            assertTrue(missingPath in audit.missingOriginals)

            // 2. export 应打包 1 张存在原图并精确统计 1 张缺失原图
            val exported = backupManager.export(Uri.fromFile(zipFile))
            assertEquals(1, exported.images)
            assertEquals(1, exported.missingImages)

            // 3. 在导入该旧备份前，若本机已删除缺失那张图片的记录（较新墓碑），导入后不应误报 missingImages！
            val deletedAt = now + 5_000L
            db.garmentDao().upsertImages(
                listOf(
                    GarmentImage(
                        id = "img-missing",
                        garmentId = "g1",
                        fileName = missingPath,
                        thumbName = "thumbs/missing_test_blob.jpg",
                        width = 100,
                        height = 100,
                        sortOrder = 1,
                        createdAt = now,
                        updatedAt = deletedAt,
                        deletedAt = deletedAt,
                    ).toEntity(),
                ),
            )
            val importedWithTombstone = backupManager.import(Uri.fromFile(zipFile))
            assertEquals("Locally tombstoned record must not trigger false-positive missingImages", 0, importedWithTombstone.missingImages)

            // 4. 若该缺失图片记录仍处于活跃状态且本地也没有对应文件，导入应准确报告 1 张缺失
            db.garmentDao().upsertImages(
                listOf(
                    GarmentImage(
                        id = "img-missing",
                        garmentId = "g1",
                        fileName = missingPath,
                        thumbName = "thumbs/missing_test_blob.jpg",
                        width = 100,
                        height = 100,
                        sortOrder = 1,
                        createdAt = now,
                        updatedAt = deletedAt + 1_000L,
                        deletedAt = null,
                    ).toEntity(),
                ),
            )
            val importedActiveMissing = backupManager.import(Uri.fromFile(zipFile))
            assertEquals(1, importedActiveMissing.missingImages)
        } finally {
            scope.cancel()
            zipFile.delete()
            images.file("images/present_test_blob.jpg").delete()
            images.file("thumbs/present_test_blob.jpg").delete()
            db.close()
        }
    }
}
