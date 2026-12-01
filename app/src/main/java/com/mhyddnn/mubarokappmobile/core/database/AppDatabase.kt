package com.mhyddnn.mubarokappmobile.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueApi
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueDao
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.MasterDataEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanDao
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitDao
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitMasterEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Database(
    entities = [
        SyncQueueEntity::class,
        PlanEntity::class,
        MasterDataEntity::class,
        VisitEntity::class,
        VisitMasterEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun planDao(): PlanDao
    abstract fun visitDao(): VisitDao
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `visit_cache` (" +
                    "`owner` TEXT NOT NULL, " +
                    "`id` INTEGER NOT NULL, " +
                    "`position` INTEGER NOT NULL, " +
                    "`json` TEXT NOT NULL, " +
                    "PRIMARY KEY(`owner`, `id`))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `visit_master_cache` (" +
                    "`owner` TEXT NOT NULL, " +
                    "`json` TEXT NOT NULL, " +
                    "PRIMARY KEY(`owner`))"
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "mubarok.db")
            .addMigrations(MIGRATION_3_4)
            .build()

    @Provides
    fun provideSyncQueueDao(db: AppDatabase): SyncQueueDao = db.syncQueueDao()

    @Provides
    fun providePlanDao(db: AppDatabase): PlanDao = db.planDao()

    @Provides
    fun provideVisitDao(db: AppDatabase): VisitDao = db.visitDao()

    @Provides
    @Singleton
    fun provideSyncQueueApi(retrofit: Retrofit): SyncQueueApi =
        retrofit.create(SyncQueueApi::class.java)
}