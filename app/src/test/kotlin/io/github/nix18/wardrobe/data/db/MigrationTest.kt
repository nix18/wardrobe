package io.github.nix18.wardrobe.data.db

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.core.model.AiTask
import io.github.nix18.wardrobe.core.model.GarmentType
import io.github.nix18.wardrobe.core.model.WornGarment
import io.github.nix18.wardrobe.core.model.ModelLook
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * 数据库迁移：按 Room 导出的旧版本 schema（app/schemas）建库、写入数据，再用当前代码打开。
 * Room 打开时会把迁移后的表结构与当前实体逐列核对，迁移写错会直接抛异常。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class MigrationTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun migrates6To7() = runTest {
        val name = "migration-6.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 6)
            db.execSQL(
                "INSERT INTO body_profiles (id, name, gender, heightCm, weightKg, bustCm, waistCm, hipCm, shoulderCm, inseamCm, skinColor, " +
                    "isDefault, appearance, sourceImage, frontImage, sideImage, backImage, createdAt, updatedAt, deletedAt) " +
                    "VALUES ('m1', '我', 'FEMALE', 165, 52, 84, 66, 90, 38.5, 75, 0, 1, '', NULL, 'images/front.jpg', 'images/side.jpg', NULL, 1, 2, NULL)",
            )
            for (task in listOf("TRY_ON", "MODEL_VIEWS", "FACE_FIX")) {
                db.execSQL("INSERT INTO prompt_overrides (family, task, system, user, updatedAt, deletedAt) VALUES ('GPT', '$task', '', '{{view}}', 1, NULL)")
            }
        }

        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val body = room.bodyProfileDao().get("m1")!!
            assertNull(body.headImage)
            assertEquals(ModelLook(), body.look, "旧模特用默认外观")
            assertEquals("images/side.jpg", body.sideImage)
            // 删除的两个任务的自定义提示词随迁移删除，否则 Room 读到不认识的枚举名会抛异常
            assertEquals(listOf(AiTask.TRY_ON), room.promptOverrideDao().getAllIncludingDeleted().map { it.task })
        } finally {
            room.close()
        }
    }

    @Test
    fun migrates7To8() = runTest {
        val name = "migration-7.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 7)
            db.execSQL(
                "INSERT INTO outfits (id, name, bodyProfileId, garmentIds, note, frontImage, sideImage, backImage, generatedBy, poseId, createdAt, updatedAt, deletedAt) " +
                    "VALUES ('o1', '白T + 牛仔裤', 'm1', '[\"g1\",\"g2\"]', '', 'images/a.jpg', NULL, NULL, '', NULL, 1, 2, NULL)",
            )
        }

        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val outfit = room.outfitDao().get("o1")!!.toDomain()
            assertEquals(emptyMap(), outfit.garmentParts, "旧记录的衣物都是整件穿上")
            assertEquals(listOf(WornGarment("g1"), WornGarment("g2")), outfit.worn)
            // 新记录：g1 这张照片只穿了长裤
            room.outfitDao().upsert(outfit.copy(id = "o2", garmentParts = mapOf("g1" to listOf(GarmentType.PANTS))).toEntity())
            assertEquals(listOf(WornGarment("g1", GarmentType.PANTS), WornGarment("g2")), room.outfitDao().get("o2")!!.toDomain().worn)
        } finally {
            room.close()
        }
    }

    @Test
    fun migrates8To9AndPreservesLegacyPose() = runTest {
        val name = "migration-8.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 8)
            db.execSQL("INSERT INTO pose_templates VALUES ('p', '我的动作', '', '{\"points\":[]}', 1, 2, NULL)")
        }
        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val pose = room.poseTemplateDao().get("p")!!.toDomain()!!
            assertNull(pose.sourceImage)
            assertEquals(false, pose.sourceMirrored)
            val updated = pose.copy(sourceImage = "images/source.jpg", sourceMirrored = true)
            room.poseTemplateDao().upsert(updated.toEntity())
            assertEquals(updated, room.poseTemplateDao().get("p")!!.toDomain())
        } finally { room.close() }
    }

    @Test
    fun migrates9To10AndPreservesPoseAndBackgroundFileReferences() = runTest {
        val name = "migration-9.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 9)
            db.execSQL("INSERT INTO pose_templates (id,name,description,skeleton,sourceImage,sourceMirrored,createdAt,updatedAt,deletedAt) " +
                "VALUES ('p','动作','','{\"points\":[]}','images/pose.jpg',0,1,2,NULL)")
        }
        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val background = io.github.nix18.wardrobe.core.model.BackgroundTemplate("bg", "背景", "images/empty.jpg", sourceImage = "images/source.jpg", createdAt = 1, updatedAt = 2)
            room.backgroundDao().upsert(background.toEntity())
            assertEquals(background, room.backgroundDao().get("bg")!!.toDomain())
            assertEquals(setOf("images/pose.jpg", "images/empty.jpg", "images/source.jpg"), room.imageReferenceDao().all().toSet())
            room.backgroundDao().softDelete("bg", 3)
            assertEquals(listOf("images/pose.jpg"), room.imageReferenceDao().all())
        } finally { room.close() }
    }

    @Test
    fun migrates10To11AndRetainsPreciseRepeatedTypesAndTheirOrder() = runTest {
        val name = "migration-10.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 10)
            db.execSQL("INSERT INTO outfits (id,name,garmentIds,note,generatedBy,garmentParts,createdAt,updatedAt) VALUES ('o','穿搭','[\"g\"]','','','{\"g\":[\"TOP\"]}',1,2)")
        }
        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val old = room.outfitDao().get("o")!!.toDomain()
            assertEquals(listOf(WornGarment("g", GarmentType.TOP)), old.worn)
            val selection = listOf(WornGarment("g", GarmentType.TOP, "inner"), WornGarment("b", GarmentType.TOP, "middle"), WornGarment("g", GarmentType.TOP, "outer"))
            room.outfitDao().upsert(old.copy(garmentSelection = selection).toEntity())
            assertEquals(selection, room.outfitDao().get("o")!!.toDomain().worn)
            assertEquals(1, room.outfitDao().getAllIncludingDeleted().size)
        } finally { room.close() }
    }

    @Test
    fun migrates11To12AndRetainsSelectedPieceSourceForHistory() = runTest {
        val name = "migration-11.db"
        val file = context.getDatabasePath(name).apply { parentFile?.mkdirs(); delete() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            create(db, version = 11)
            db.execSQL("INSERT INTO outfits (id,name,garmentIds,note,generatedBy,garmentParts,garmentSelection,createdAt,updatedAt) VALUES ('o','history','[]','','','{}','[]',1,2)")
        }
        val room = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*Migrations.ALL).build()
        try {
            val part = io.github.nix18.wardrobe.core.model.TryOnPart(GarmentType.ACCESSORY, name="蓝色发箍", id="band", categoryId="cat-headband")
            val selection = listOf(WornGarment("g", part.type, part.id, part, "images/original.jpg"))
            val old = room.outfitDao().get("o")!!.toDomain()
            room.outfitDao().upsert(old.copy(garmentSelection = selection).toEntity())
            assertEquals(selection, room.outfitDao().get("o")!!.toDomain().worn)
            assertEquals(listOf("images/original.jpg"), room.imageReferenceDao().all())
            val category = io.github.nix18.wardrobe.core.model.DefaultTaxonomy.all(0).first { it.id=="cat-headband" }
            room.taxonomyDao().upsert(category.toEntity())
            assertEquals("cat-hair", room.taxonomyDao().get("cat-headband")!!.parentId)
            room.outfitDao().softDelete("o",3)
            assertEquals(emptyList(), room.imageReferenceDao().all())
        } finally { room.close() }
    }

    /** 按导出的 schema 建表，并把版本号与 Room 的校验哈希写成该版本 */
    private fun create(db: SQLiteDatabase, version: Int) {
        val schema = Json.parseToJsonElement(File("schemas/${AppDatabase::class.java.name}/$version.json").readText())
            .jsonObject.getValue("database").jsonObject
        for (entity in schema.getValue("entities").jsonArray.map { it.jsonObject }) {
            val table = entity.string("tableName")
            db.execSQL(entity.string("createSql").replace("\${TABLE_NAME}", table))
            entity["indices"]?.jsonArray?.forEach { index -> db.execSQL(index.jsonObject.string("createSql").replace("\${TABLE_NAME}", table)) }
        }
        schema.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
        db.version = version
        check(schema.getValue("version").jsonPrimitive.content.toInt() == version)
    }

    private fun JsonObject.string(key: String) = getValue(key).jsonPrimitive.content
}
