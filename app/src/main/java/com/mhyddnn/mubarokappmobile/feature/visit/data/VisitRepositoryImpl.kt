package com.mhyddnn.mubarokappmobile.feature.visit.data

import com.google.gson.Gson
import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.core.common.map
import com.mhyddnn.mubarokappmobile.core.common.mapItems
import com.mhyddnn.mubarokappmobile.core.datastore.SessionManager
import com.mhyddnn.mubarokappmobile.core.network.safeApiCall
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueDao
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.core.sync.SyncScheduler
import com.mhyddnn.mubarokappmobile.core.sync.isTransient
import com.mhyddnn.mubarokappmobile.feature.visit.domain.CreateVisitOutcome
import com.mhyddnn.mubarokappmobile.feature.visit.domain.NewVisit
import com.mhyddnn.mubarokappmobile.feature.visit.domain.PendingVisit
import com.mhyddnn.mubarokappmobile.feature.visit.domain.Visit
import com.mhyddnn.mubarokappmobile.feature.visit.domain.VisitMasterData
import com.mhyddnn.mubarokappmobile.feature.visit.domain.VisitRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

private const val KIND_VISIT_CREATE = "visit-create"
private const val KIND_VISIT_STATUS = "visit-status" // <-- DITAMBAHKAN

class VisitRepositoryImpl @Inject constructor(
    private val api: VisitApi,
    private val dao: VisitDao,
    private val syncQueueDao: SyncQueueDao,
    private val sessionManager: SessionManager,
    private val syncScheduler: SyncScheduler,
) : VisitRepository {
    private val gson = Gson()

    private suspend fun owner(): String? = sessionManager.session.first()?.username

    private fun VisitCacheEntity.toDomain(): Visit = gson.fromJson(json, VisitDto::class.java).toDomain()

    override suspend fun getVisits(page: Int, limit: Int, search: String?): Result<Page<Visit>> {
        val result = safeApiCall { api.getVisits(page, limit, search) }.map { it.toPage() }
        val owner = owner()
        if (result is Result.Success && owner != null) {
            val entities = result.data.items.mapIndexed { index, dto ->
                VisitCacheEntity(owner, dto.id, (page - 1) * limit + index, gson.toJson(dto))
            }
            if (page == 1) dao.replace(owner, entities) else dao.upsert(entities)
        }
        return result.map { it.mapItems(VisitDto::toDomain) }
    }

    override suspend fun cachedVisits(): List<Visit> =
        owner()?.let { dao.all(it).map { entity -> entity.toDomain() } }.orEmpty()

    override suspend fun cachedVisit(id: Int): Visit? =
        owner()?.let { dao.get(it, id)?.toDomain() }

    override suspend fun getVisit(id: Int): Result<Visit> {
        val result = safeApiCall { api.getVisit(id) }
        val owner = owner()
        if (result is Result.Success && owner != null) {
            dao.get(owner, id)?.let { dao.upsert(listOf(it.copy(json = gson.toJson(result.data)))) }
        }
        return result.map { it.toDomain() }
    }

    override suspend fun getMasterData(): Result<VisitMasterData> {
        val owner = owner()
        val fresh = safeApiCall { api.getMarketAreas() }.map { VisitMasterCacheDto(it) }
        if (fresh is Result.Success) {
            owner?.let { dao.upsertMaster(VisitMasterCacheEntity(it, gson.toJson(fresh.data))) }
            return Result.Success(fresh.data.toDomain())
        }
        val error = fresh as Result.Error
        val cached = owner?.let { dao.master(it) }
            ?: return error.copy(message = "${error.message} Buka form ini sekali saat online.")
        return Result.Success(gson.fromJson(cached.json, VisitMasterCacheDto::class.java).toDomain(error.message))
    }

    override suspend fun cachedMasterData(): VisitMasterData? = owner()
        ?.let { dao.master(it) }
        ?.let { gson.fromJson(it.json, VisitMasterCacheDto::class.java).toDomain() }

    override suspend fun createVisit(visit: NewVisit): Result<CreateVisitOutcome> {
        val owner = owner() ?: return Result.Error("Belum login")
        val request = visit.toRequest()
        val key = UUID.randomUUID().toString()
        val result = safeApiCall { api.createVisit(key, request) }
        if (result !is Result.Error || !result.isTransient()) {
            return result.map { CreateVisitOutcome.Created(it.toDomain()) }
        }
        syncQueueDao.insert(
            SyncQueueEntity(id = key, owner = owner, kind = KIND_VISIT_CREATE, path = "visit", body = gson.toJson(request)),
        )
        syncScheduler.schedule()
        return Result.Success(CreateVisitOutcome.Queued)
    }

    // <-- FUNGSI INI SEBELUMNYA HILANG, SEKARANG DITAMBAHKAN -->
    override suspend fun updateStatus(visitId: Int, status: String) {
        val owner = checkNotNull(owner()) { "Belum login" }
        syncQueueDao.insert(
            SyncQueueEntity(
                id = UUID.randomUUID().toString(),
                owner = owner,
                kind = KIND_VISIT_STATUS,
                path = "visit/$visitId/update-status",
                body = gson.toJson(UpdateVisitStatusRequest(status)),
                method = SyncQueueEntity.METHOD_PATCH,
            ),
        )
        syncScheduler.schedule()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override val pendingVisits: Flow<List<PendingVisit>> = sessionManager.session.flatMapLatest { session ->
        if (session == null) flowOf(emptyList())
        else syncQueueDao.observe(session.username, KIND_VISIT_CREATE).map { items ->
            items.map { item ->
                val request = gson.fromJson(item.body, CreateVisitRequest::class.java)
                PendingVisit(item.id, request.storeName, request.visitDate, item.error.takeIf { item.status == SyncQueueEntity.STATUS_FAILED })
            }
        }
    }

    override suspend fun retryPending(id: String) {
        owner()?.let { syncQueueDao.retry(id, it); syncScheduler.schedule() }
    }

    override suspend fun discardPending(id: String) {
        owner()?.let { syncQueueDao.delete(id, it) }
    }
}