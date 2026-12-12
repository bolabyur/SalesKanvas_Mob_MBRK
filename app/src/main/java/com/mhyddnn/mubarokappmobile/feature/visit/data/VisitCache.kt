package com.mhyddnn.mubarokappmobile.feature.visit.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Entity(tableName = "visit_cache", primaryKeys = ["owner", "id"])
data class VisitCacheEntity(
    val owner: String,
    val id: Int,
    val position: Int,
    val json: String,
)

@Entity(tableName = "visit_master_cache")
data class VisitMasterCacheEntity(
    @PrimaryKey val owner: String,
    val json: String,
)

@Dao
interface VisitDao {
    @Query("SELECT * FROM visit_cache WHERE owner = :owner ORDER BY position")
    suspend fun all(owner: String): List<VisitCacheEntity>

    @Query("SELECT * FROM visit_cache WHERE owner = :owner AND id = :id")
    suspend fun get(owner: String, id: Int): VisitCacheEntity?

    @Upsert
    suspend fun upsert(items: List<VisitCacheEntity>)

    @Query("DELETE FROM visit_cache WHERE owner = :owner")
    suspend fun clear(owner: String)

    @Transaction
    suspend fun replace(owner: String, items: List<VisitCacheEntity>) {
        clear(owner)
        upsert(items)
    }

    @Query("SELECT * FROM visit_master_cache WHERE owner = :owner")
    suspend fun master(owner: String): VisitMasterCacheEntity?

    @Upsert
    suspend fun upsertMaster(item: VisitMasterCacheEntity)
}
