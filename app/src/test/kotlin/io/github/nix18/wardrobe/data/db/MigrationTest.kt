package io.github.nix18.wardrobe.data.db

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.nix18.wardrobe.core.model.AiTask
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
