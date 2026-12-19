package com.mhyddnn.mubarokappmobile.feature.invoice_outlet.data

import com.google.gson.Gson
import com.mhyddnn.mubarokappmobile.core.common.map
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.core.network.safeApiCall
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueDao
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.core.sync.SyncScheduler
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.domain.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.UUID
import javax.inject.Inject

private const val KIND_INVOICE_CREATE = "invoice-create"

class InvoiceOutletRepositoryImpl @Inject constructor(
    private val api: InvoiceOutletApi,
    private val dao: InvoiceOutletDao,
    private val syncQueueDao: SyncQueueDao,
    private val sessionManager: SessionManager,
    private val syncScheduler: SyncScheduler,
) : InvoiceOutletRepository {

    private val gson = Gson()

    private suspend fun owner(): String? = sessionManager.session.first()?.username

    private fun InvoiceOutletEntity.toDomain(): InvoiceOutlet {
        val dto = gson.fromJson(json, InvoiceOutletDto::class.java)
        return dto.toDomain()
    }

    private fun InvoiceOutletDto.toDomain(): InvoiceOutlet = InvoiceOutlet(
        id = id,
        documentNumber = documentNumber,
        outletName = outlet?.namaToko,
        totalTagihan = totalTagihan?.toDoubleOrNull() ?: 0.0,
        tglInvoice = tglInvoice?.take(10).orEmpty(),
        status = status.orEmpty(),
        tipePembayaran = tipePembayaran.orEmpty()
    )

    override suspend fun getInvoices(): Result<List<InvoiceOutlet>> {
        val result = safeApiCall { api.getInvoices() }
        val owner = owner()

        if (result is Result.Success && owner != null) {
            val entities = result.data.mapIndexed { i, dto ->
                InvoiceOutletEntity(owner, dto.id, position = i, json = gson.toJson(dto))
            }
            dao.replace(owner, entities)
        }

        return result.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun cachedInvoices(): List<InvoiceOutlet> =
        owner()?.let { dao.all(it).map { e -> e.toDomain() } }.orEmpty()

    override suspend fun getInvoice(id: Int): Result<InvoiceOutlet> {
        val result = safeApiCall { api.getInvoice(id) }
        val owner = owner()
        if (result is Result.Success && owner != null) {
            dao.get(owner, id)?.let { dao.upsert(listOf(it.copy(json = gson.toJson(result.data)))) }
        }
        return result.map { it.toDomain() }
    }

    override suspend fun cachedInvoice(id: Int): InvoiceOutlet? =
        owner()?.let { dao.get(it, id)?.toDomain() }

    override suspend fun getInvoiceDetail(id: Int): Result<InvoiceOutletDto> {
        val result = safeApiCall { api.getInvoice(id) }
        val owner = owner()
        if (result is Result.Success && owner != null) {
            dao.get(owner, id)?.let { dao.upsert(listOf(it.copy(json = gson.toJson(result.data)))) }
        }
        return result
    }

    override suspend fun cachedInvoiceDetail(id: Int): InvoiceOutletDto? =
        owner()?.let { ownerName ->
            dao.get(ownerName, id)?.let { e -> gson.fromJson(e.json, InvoiceOutletDto::class.java) }
        }

    override suspend fun createInvoice(invoice: NewInvoiceOutlet): Result<CreateInvoiceOutcome> {
        val owner = owner() ?: return Result.Error("Belum login")
        val formattedDate = if (invoice.tglInvoice.length == 10) "${invoice.tglInvoice}T00:00:00.000Z" else invoice.tglInvoice

        val request = CreateInvoiceRequest(
            outletId = invoice.outletId,
            salesKanvasPlanId = invoice.salesKanvasPlanId,
            tipePembayaran = invoice.tipePembayaran,
            tglInvoice = formattedDate,
            details = invoice.details.map { CreateInvoiceDetailRequest(it.produkId, it.qty) }
        )

        val key = UUID.randomUUID().toString()

        return try {
            val response = api.createInvoice(key, request)
            if (response.isSuccessful) {
                val body = response.body()?.data
                if (body != null) {
                    Result.Success(CreateInvoiceOutcome.Created(body.toDomain()))
                } else {
                    Result.Error("Respons server kosong")
                }
            } else {
                val errorBody = response.errorBody()?.string()
                val errorMessage = try {
                    val json = com.google.gson.JsonParser.parseString(errorBody).asJsonObject
                    json.get("message")?.asString ?: "Gagal membuat invoice"
                } catch (_: Exception) {
                    "Gagal membuat invoice (HTTP ${response.code()})"
                }
                Result.Error(errorMessage)
            }
        } catch (_: Exception) {
            syncQueueDao.insert(
                SyncQueueEntity(id = key, owner = owner, kind = KIND_INVOICE_CREATE, path = "transaksi/invoice", body = gson.toJson(request))
            )
            syncScheduler.schedule()
            Result.Success(CreateInvoiceOutcome.Queued)
        }
    }

    override suspend fun cancelInvoice(id: Int): Result<Unit> {
        val result = safeApiCall { api.cancelInvoice(id) }
        val owner = owner()
        return when (result) {
            is Result.Success -> {
                markCancelledInCache(owner, id)
                Result.Success(Unit)
            }
            is Result.Error -> {
                // Backend: 404 "Invoice tidak ditemukan atau sudah batal" -> idempoten sukses.
                if (result.code == 404) {
                    markCancelledInCache(owner, id)
                    Result.Success(Unit)
                } else {
                    result
                }
            }
            Result.Loading -> Result.Error("Permintaan masih berjalan")
        }
    }

    private suspend fun markCancelledInCache(owner: String?, id: Int) {
        if (owner == null) return
        val entity = dao.get(owner, id) ?: return
        val dto = gson.fromJson(entity.json, InvoiceOutletDto::class.java)
        val updated = dto.copy(status = "BATAL")
        dao.upsert(listOf(entity.copy(json = gson.toJson(updated))))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override val pendingInvoices: Flow<List<PendingInvoiceOutlet>> = sessionManager.session.flatMapLatest { s ->
        if (s == null) flowOf(emptyList())
        else syncQueueDao.observe(s.username, KIND_INVOICE_CREATE).map { items ->
            items.map { entity ->
                val req = gson.fromJson(entity.body, CreateInvoiceRequest::class.java)
                PendingInvoiceOutlet(
                    id = entity.id,
                    outletId = req.outletId,
                    totalTagihan = 0.0,
                    failedMessage = entity.error.takeIf { entity.status == SyncQueueEntity.STATUS_FAILED }
                )
            }
        }
    }

    override suspend fun retryPending(id: String) {
        owner()?.let { syncQueueDao.retry(id, it); syncScheduler.schedule() }
    }

    override suspend fun discardPending(id: String) {
        owner()?.let { syncQueueDao.delete(id, it) }
    }

    override suspend fun getPlans(): Result<List<PlanDto>> =
        safeApiCall { api.getPlans() }.map { it.items.orEmpty() }

    override suspend fun getOutlets(): Result<List<OutletDto>> =
        safeApiCall { api.getOutlets() }

    override suspend fun getProducts(): Result<List<ProductDto>> =
        safeApiCall { api.getProducts() }
}