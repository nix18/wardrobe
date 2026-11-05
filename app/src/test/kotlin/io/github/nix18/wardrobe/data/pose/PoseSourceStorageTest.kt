package io.github.nix18.wardrobe.data.pose

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.core.domain.PosePresets
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.image.ImageStore
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.*

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], application = Application::class)
class PoseSourceStorageTest {
    @Test fun sourceSurvivesSaveAndMirrorAndIsRemovedOnDelete() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val store = ImageStore(context)
        val repository = PoseRepository(db.poseTemplateDao(), store)
        val photo = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        for (y in 0 until 64) for (x in 0 until 64) photo.setPixel(x, y, if (x < 32) Color.RED else Color.BLUE)
        try {
            val template = repository.create("photo", "", PosePresets.all.first().skeleton, photo)
            assertFalse(photo.isRecycled)
            val source = assertNotNull(template.sourceImage)
            val original = store.file(source).readBytes()
            repository.mirror(template.id)
            val guide = assertNotNull(repository.guide(template.id))
            assertEquals(source, guide.sourceImage)
            assertTrue(guide.sourceMirrored)
            val payload = store.readPoseForAi(source, guide.sourceMirrored)
            val flipped = BitmapFactory.decodeByteArray(payload.bytes, 0, payload.bytes.size)
            val left = flipped.getPixel(8, 32)
            val right = flipped.getPixel(56, 32)
            assertTrue(Color.blue(left) > Color.red(left))
            assertTrue(Color.red(right) > Color.blue(right))
            assertContentEquals(original, store.file(source).readBytes())
            flipped.recycle()
            repository.delete(template.id)
            assertFalse(store.exists(source))
            assertFalse(store.exists(store.thumbOf(source)))
        } finally { photo.recycle(); db.close() }
    }
}
