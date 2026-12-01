package com.mhyddnn.mubarokappmobile.feature.visit.domain

import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    suspend fun getVisits(page: Int = 1, limit: Int = 10): Result<Page<Visit>>
    suspend fun cachedVisits(): List<Visit>
    suspend fun cachedVisit(id: Int): Visit?
    suspend fun getVisit(id: Int): Result<Visit>

    /** Offline → salinan terakhir di HP (`offlineMessage`). */
    suspend fun getMasterData(): Result<VisitMasterData>
    suspend fun cachedMasterData(): VisitMasterData?

    /** Online dulu (Error = ditolak server); gagal sementara → `Queued`. */
    suspend fun createVisit(visit: NewVisit): Result<CreateVisitOutcome>

    /** Selalu lewat antrean sinkron, juga saat online. */
    suspend fun updateStatus(visitId: Int, status: String)

    val pendingVisits: Flow<List<PendingVisit>>
    suspend fun retryPending(id: String)
    suspend fun discardPending(id: String)
}