package io.github.nix18.wardrobe.data.background

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.PoseTemplateEntity
import io.github.nix18.wardrobe.data.image.ImageStore
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class BackgroundStorageTest {
    @Test fun activeTemplatesKeepOldFilesWhileOrphansAndDeletedBackgroundsAreRemoved() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val images = ImageStore(context)
        val repository = BackgroundRepository(db.backgroundDao(), images)
        val old = System.currentTimeMillis() - 7_200_000
        fun create(name: String, aged: Boolean = true) = images.file(name).apply {
            parentFile!!.mkdirs(); writeBytes(byteArrayOf(1, 2, 3)); if (aged) setLastModified(old)
        }
        try {
            val paths = listOf("images/pose.jpg", "images/scene.jpg", "images/source.jpg")
            for (path in paths) { create(path); create(images.thumbOf(path)) }
            val orphan = create("images/orphan.jpg")
            val fresh = create("images/draft.jpg", aged = false)
            db.poseTemplateDao().upsert(PoseTemplateEntity(id = "pose", name = "pose", description = "", skeleton = "{\"points\":[]}",
                sourceImage = paths[0], createdAt = 1, updatedAt = 1, deletedAt = null))
            val background = repository.create("test", paths[1], paths[2])
            repository.rename(background.id, "renamed")
            assertEquals("renamed", repository.get(background.id)!!.name)
            images.cleanupUnreferenced(db.imageReferenceDao().all())
            paths.forEach { assertTrue(images.exists(it)); assertTrue(images.exists(images.thumbOf(it))) }
            assertFalse(orphan.exists()); assertTrue(fresh.exists())
            repository.delete(background.id)
            assertNull(repository.get(background.id))
            assertTrue(images.exists(paths[0]))
            paths.drop(1).forEach { assertFalse(images.exists(it)); assertFalse(images.exists(images.thumbOf(it))) }
        } finally { db.close() }
    }
}
