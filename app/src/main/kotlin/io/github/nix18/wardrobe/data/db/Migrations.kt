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

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
}
