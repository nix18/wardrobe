package io.github.nix18.wardrobe.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.nix18.wardrobe.data.db.AiProviderDao
import io.github.nix18.wardrobe.data.db.BackgroundDao
import io.github.nix18.wardrobe.data.db.AppDatabase
import io.github.nix18.wardrobe.data.db.BodyProfileDao
import io.github.nix18.wardrobe.data.db.GarmentDao
import io.github.nix18.wardrobe.data.db.Migrations
import io.github.nix18.wardrobe.data.db.OutfitDao
import io.github.nix18.wardrobe.data.db.PoseTemplateDao
import io.github.nix18.wardrobe.data.db.PromptOverrideDao
import io.github.nix18.wardrobe.data.db.SyncStampDao
import io.github.nix18.wardrobe.data.db.TaxonomyDao
import io.github.nix18.wardrobe.data.db.VectorDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

/** 应用级协程作用域：用于不随界面销毁的后台工作（索引、同步等） */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(*Migrations.ALL)
            .build()

    @Provides fun garmentDao(db: AppDatabase): GarmentDao = db.garmentDao()

    @Provides fun taxonomyDao(db: AppDatabase): TaxonomyDao = db.taxonomyDao()

    @Provides fun bodyProfileDao(db: AppDatabase): BodyProfileDao = db.bodyProfileDao()

    @Provides fun outfitDao(db: AppDatabase): OutfitDao = db.outfitDao()

    @Provides fun aiProviderDao(db: AppDatabase): AiProviderDao = db.aiProviderDao()

    @Provides fun promptOverrideDao(db: AppDatabase): PromptOverrideDao = db.promptOverrideDao()

    @Provides fun syncStampDao(db: AppDatabase): SyncStampDao = db.syncStampDao()

    @Provides fun poseTemplateDao(db: AppDatabase): PoseTemplateDao = db.poseTemplateDao()

    @Provides fun backgroundDao(db: AppDatabase): BackgroundDao = db.backgroundDao()

    @Provides fun vectorDao(db: AppDatabase): VectorDao = db.vectorDao()

    @Provides
    @Singleton
    fun okHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    @Provides
    @Singleton
    @ApplicationScope
    fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun workManager(@ApplicationContext context: Context): WorkManager = WorkManager.getInstance(context)
}
