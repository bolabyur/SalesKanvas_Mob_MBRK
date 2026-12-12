package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data

import androidx.room.*

@Entity(tableName = "invoice_outlet_cache", primaryKeys = ["owner", "id"])
data class InvoiceOutletEntity(
    val owner: String,
    val id: Int,
    val position: Int,
    val json: String
)

@Dao
interface InvoiceOutletDao {

    @Query("SELECT * FROM invoice_outlet_cache WHERE owner = :owner ORDER BY position")
    suspend fun all(owner: String): List<InvoiceOutletEntity>

    @Query("SELECT * FROM invoice_outlet_cache WHERE owner = :owner AND id = :id")
    suspend fun get(owner: String, id: Int): InvoiceOutletEntity?

    @Upsert
    suspend fun upsert(items: List<InvoiceOutletEntity>)

    @Query("DELETE FROM invoice_outlet_cache WHERE owner = :owner")
    suspend fun clear(owner: String)

    @Transaction
    suspend fun replace(owner: String, items: List<InvoiceOutletEntity>) {
        clear(owner)
        upsert(items)
    }
}