package io.github.nix18.wardrobe.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 数据库迁移。只做加列等向后兼容的变更，保证用户数据不丢失。
 * 新增列的 NOT NULL 约束与默认值需与实体一致，Room 打开数据库时会校验表结构。
 */
object Migrations {

    /** 1 → 2：AI 试穿。模特增加外貌描述与三视图底图，搭配增加生成的三视图 */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE body_profiles ADD COLUMN appearance TEXT NOT NULL DEFAULT ''")
            listOf("sourceImage", "frontImage", "sideImage", "backImage").forEach {
                db.execSQL("ALTER TABLE body_profiles ADD COLUMN $it TEXT")
            }
            listOf("frontImage", "sideImage", "backImage").forEach {
                db.execSQL("ALTER TABLE outfits ADD COLUMN $it TEXT")
            }
            db.execSQL("ALTER TABLE outfits ADD COLUMN generatedBy TEXT NOT NULL DEFAULT ''")
        }
    }

    /** 2 → 3：AI 服务增加并发上限与重试设置（空值表示按服务类型取默认值） */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE ai_providers ADD COLUMN maxConcurrency INTEGER NOT NULL DEFAULT 2")
            db.execSQL("ALTER TABLE ai_providers ADD COLUMN maxRetries INTEGER")
            db.execSQL("ALTER TABLE ai_providers ADD COLUMN retryOnTimeout INTEGER")
        }
    }

    /** 3 → 4：AI 服务与提示词参与同步，删除改为标记删除（墓碑） */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE ai_providers ADD COLUMN deletedAt INTEGER")
            db.execSQL("ALTER TABLE prompt_overrides ADD COLUMN deletedAt INTEGER")
        }
    }

    /** 4 → 5：衣物类别可多选。新增 categoryIds（JSON 数组），用原来的单个类别填充；categoryId 保留为主类别 */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE garments ADD COLUMN categoryIds TEXT NOT NULL DEFAULT '[]'")
            // 类别 id 为 UUID 或固定的 cat-xxx，不含需要转义的字符
            db.execSQL("UPDATE garments SET categoryIds = '[\"' || categoryId || '\"]' WHERE categoryId IS NOT NULL")
        }
    }

    /** 5 → 6：试穿动作。新增用户动作模板表，试穿记录记下所用的动作 */
    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `pose_templates` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, " +
                    "`skeleton` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, PRIMARY KEY(`id`))",
            )
            db.execSQL("ALTER TABLE outfits ADD COLUMN poseId TEXT")
        }
    }

    /**
     * 6 → 7：模特由一张设定图切出四张图。新增头肩特写与默认外观（妆容、美颜、表情、画面风格，JSON，空对象为默认值）；
     * 不再有“生成模特其他视角”“脸部修复”两个任务，删掉它们的自定义提示词（Room 读到不认识的枚举名会直接抛异常）
     */
    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE body_profiles ADD COLUMN headImage TEXT")
            db.execSQL("ALTER TABLE body_profiles ADD COLUMN look TEXT NOT NULL DEFAULT '{}'")
            db.execSQL("DELETE FROM prompt_overrides WHERE task IN ('MODEL_VIEWS', 'FACE_FIX')")
        }
    }

    /** 试穿记录记下只穿了照片中哪几类的衣物（一张照片里有几类衣物时） */
    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE outfits ADD COLUMN garmentParts TEXT NOT NULL DEFAULT '{}'")
        }
    }

    /** 8 → 9：保留照片动作的原图与镜像状态，旧动作仍可读取。 */
    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE pose_templates ADD COLUMN sourceImage TEXT")
            db.execSQL("ALTER TABLE pose_templates ADD COLUMN sourceMirrored INTEGER NOT NULL DEFAULT 0")
        }
    }

    /** 9 → 10：可复用的背景模板，试穿记录保留背景选择。 */
    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS background_templates (id TEXT NOT NULL, name TEXT NOT NULL, image TEXT NOT NULL, " +
                "description TEXT NOT NULL, sourceImage TEXT, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, deletedAt INTEGER, PRIMARY KEY(id))")
            db.execSQL("ALTER TABLE outfits ADD COLUMN backgroundId TEXT")
        }
    }

    /** 10 → 11：按件恢复试穿选择及顺序，同类别叠穿不再合并。 */
    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE outfits ADD COLUMN garmentSelection TEXT NOT NULL DEFAULT '[]'")
        }
    }

    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE taxonomy ADD COLUMN parentId TEXT")
            // 向量是可重建的派生数据；新文档按单品标识，不能继续使用整图缓存。
            db.execSQL("DELETE FROM garment_vectors")
        }
    }

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
}
