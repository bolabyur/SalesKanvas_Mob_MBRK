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
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletDao
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data.InvoiceOutletEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.MasterDataEntity
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanDao
import com.mhyddnn.mubarokappmobile.feature.plan.data.PlanEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitDao
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitCacheEntity
import com.mhyddnn.mubarokappmobile.feature.visit.data.VisitMasterCacheEntity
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
        VisitCacheEntity::class,
        VisitMasterCacheEntity::class,
        InvoiceOutletEntity::class
    ],
    version = 5,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun planDao(): PlanDao
    abstract fun visitDao(): VisitDao
    abstract fun invoiceOutletDao(): InvoiceOutletDao
}

// Asumsi migrasi lama kamu (1->2)
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `visit_cache` (`owner` TEXT NOT NULL, `id` INTEGER NOT NULL, `position` INTEGER NOT NULL, `json` TEXT NOT NULL, PRIMARY KEY(`owner`, `id`))",
        )
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS `visit_master_cache` (`owner` TEXT NOT NULL, `json` TEXT NOT NULL, PRIMARY KEY(`owner`))",
        )
    }
}

// ⚠️ PENTING: Pastikan kamu masih punya MIGRATION_2_3 dan MIGRATION_3_4 di projectmu.
// Jika tadinya ada di file ini tapi terhapus, kamu harus memasukkannya kembali.
// Di bawah ini saya asumsikan MIGRATION_3_4 yang kita buat sebelumnya sudah ada.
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

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `invoice_outlet_cache` (" +
                    "`owner` TEXT NOT NULL, " +
                    "`id` INTEGER NOT NULL, " +
                    "`position` INTEGER NOT NULL, " +
                    "`json` TEXT NOT NULL, " +
                    "PRIMARY KEY(`owner`, `id`))"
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
            // Daftarkan semua migrasi di sini!
            .addMigrations(MIGRATION_1_2, MIGRATION_3_4, MIGRATION_4_5)
            .build()

    @Provides
    fun provideSyncQueueDao(db: AppDatabase): SyncQueueDao = db.syncQueueDao()

    @Provides
    fun providePlanDao(db: AppDatabase): PlanDao = db.planDao()

    @Provides
    fun provideVisitDao(db: AppDatabase): VisitDao = db.visitDao()

    // Ini yang belum ada di kodemu!
    @Provides
    fun provideInvoiceOutletDao(db: AppDatabase): InvoiceOutletDao = db.invoiceOutletDao()

    @Provides
    @Singleton
    fun provideSyncQueueApi(retrofit: Retrofit): SyncQueueApi = retrofit.create(SyncQueueApi::class.java)
}