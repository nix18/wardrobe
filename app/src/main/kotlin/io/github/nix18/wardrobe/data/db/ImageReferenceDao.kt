package io.github.nix18.wardrobe.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import io.github.nix18.wardrobe.core.model.WornGarment

/** 本地文件生命周期的唯一引用清单，避免新增图片类型后被启动清理误删。 */
@Dao
interface ImageReferenceDao {
    @Query("""
        SELECT fileName AS path FROM garment_images WHERE deletedAt IS NULL
        UNION SELECT thumbName FROM garment_images WHERE deletedAt IS NULL
        UNION SELECT sourceImage FROM body_profiles WHERE deletedAt IS NULL AND sourceImage IS NOT NULL
        UNION SELECT frontImage FROM body_profiles WHERE deletedAt IS NULL AND frontImage IS NOT NULL
        UNION SELECT sideImage FROM body_profiles WHERE deletedAt IS NULL AND sideImage IS NOT NULL
        UNION SELECT backImage FROM body_profiles WHERE deletedAt IS NULL AND backImage IS NOT NULL
        UNION SELECT headImage FROM body_profiles WHERE deletedAt IS NULL AND headImage IS NOT NULL
        UNION SELECT frontImage FROM outfits WHERE deletedAt IS NULL AND frontImage IS NOT NULL
        UNION SELECT sideImage FROM outfits WHERE deletedAt IS NULL AND sideImage IS NOT NULL
        UNION SELECT backImage FROM outfits WHERE deletedAt IS NULL AND backImage IS NOT NULL
        UNION SELECT sourceImage FROM pose_templates WHERE deletedAt IS NULL AND sourceImage IS NOT NULL
        UNION SELECT image FROM background_templates WHERE deletedAt IS NULL
        UNION SELECT sourceImage FROM background_templates WHERE deletedAt IS NULL AND sourceImage IS NOT NULL
    """)
    suspend fun entityFiles(): List<String>

    @Query("SELECT garmentSelection FROM outfits WHERE deletedAt IS NULL")
    suspend fun outfitSelections(): List<OutfitSelectionRow>

    @Transaction
    suspend fun all(): List<String> = entityFiles() + outfitSelections().flatMap { row -> row.garmentSelection.mapNotNull { it.sourceFile } }

}

data class OutfitSelectionRow(val garmentSelection: List<WornGarment>)
