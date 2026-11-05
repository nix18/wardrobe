package io.github.nix18.wardrobe.core.domain

import io.github.nix18.wardrobe.core.model.*
import org.junit.Test
import kotlin.test.*

class LayeredGeometryTest {
    @Test fun turnIsDifferentFromMirroringAndKeepsSameRaisedArmWithBothMirrorStates() {
        val photo = PoseSkeleton(PosePresets.get("pose-wave")!!.skeleton.points.map { it?.copy(z = null) })
        for (s in listOf(photo, photo.mirrored())) {
            val raised = listOf(PoseJoint.RIGHT_WRIST, PoseJoint.LEFT_WRIST).minBy { s[it]!!.y }
            val back = assertNotNull(PoseViews.project(s, TryOnView.BACK))
            assertEquals(s[raised]!!.y, back[raised]!!.y)
            assertTrue((s[raised]!!.x - 0.5f) * (back[raised]!!.x - 0.5f) < 0)
            val other = if (raised == PoseJoint.RIGHT_WRIST) PoseJoint.LEFT_WRIST else PoseJoint.RIGHT_WRIST
            assertTrue(back[raised]!!.y < back[other]!!.y)
            assertNull(back[PoseJoint.NOSE])
        }
    }
    @Test fun cropMoveRetainsSizeAndResizeNeverCrossesOrLeavesPhoto() {
        val box = NormalizedRect(0.2f, 0.2f, 0.8f, 0.7f)
        val moved = GarmentCrop.move(box, -3f, 4f)
        assertEquals(box.width, moved.width, 0.0001f)
        assertEquals(box.height, moved.height, 0.0001f)
        for (corner in 0..3) for (x in listOf(-3f, 0.5f, 4f)) for (y in listOf(-2f, 0.6f, 3f)) {
            assertTrue(GarmentCrop.corner(box, corner, x, y).isValid())
        }
    }
}
