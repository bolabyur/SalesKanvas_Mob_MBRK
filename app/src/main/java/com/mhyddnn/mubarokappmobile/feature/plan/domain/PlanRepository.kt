package com.mhyddnn.mubarokappmobile.feature.plan.domain

import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.common.Result
import kotlinx.coroutines.flow.Flow

interface PlanRepository {

    suspend fun getPlans(page: Int = 1, limit: Int = 10): Result<Page<Plan>>

    suspend fun cachedPlans(): List<Plan>

    suspend fun cachedPlan(id: Int): Plan?

    suspend fun getPlan(id: Int): Result<Plan>

    suspend fun getMasterData(): Result<PlanMasterData>

    suspend fun cachedMasterData(): PlanMasterData?

    suspend fun createPlan(plan: NewPlan): Result<CreatePlanOutcome>

    val pendingPlans: Flow<List<PendingPlan>>

    suspend fun updateStatus(planId: Int, status: String)

    val pendingStatuses: Flow<List<PendingPlanStatus>>

    suspend fun updatePlan(planId: Int, update: PlanUpdate): Result<UpdatePlanOutcome>

    val pendingUpdates: Flow<List<PendingPlanUpdate>>

    suspend fun retryPending(id: String)

    suspend fun discardPending(id: String)
}