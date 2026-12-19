package com.mhyddnn.mubarokappmobile.feature.plan.domain

data class Plan(
    val id: Int,
    val invoice: String,
    val status: String,
    val invoiceDate: String?,
    val departDate: String?,
    val returnDate: String?,
    val note: String?,
    val revision: Int,
    val revisedTo: String?,
    val vehicle: String?,
    val marketArea: String?,
    val personnel: List<PlanPersonnel>,
    val products: List<PlanProduct>,
    val kasbon: List<PlanKasbon>,
    val marketAreaId: Int? = null,
    val vehicleId: Int? = null,
)

data class PlanPersonnel(val name: String, val position: String)

data class PlanProduct(val code: String?, val name: String, val qty: Double)

data class PlanKasbon(val name: String, val price: Long, val qty: Int)

data class PlanOption(val id: Int, val label: String)

data class PlanMasterData(
    val marketAreas: List<PlanOption>,
    val vehicles: List<PlanOption>,
    val employees: List<PlanOption>,
    val products: List<PlanOption>,
    val kasbonTypes: List<PlanOption>,
    val offlineMessage: String? = null,
)

sealed interface CreatePlanOutcome {
    data class Created(val plan: Plan) : CreatePlanOutcome
    data object Queued : CreatePlanOutcome
}

data class PendingPlan(
    val id: String,
    val departDate: String,
    val marketArea: String?,
    val vehicle: String?,
    val note: String?,
    val failedMessage: String?,
)

data class NewPlan(
    val invoiceDate: String,
    val departDate: String,
    val returnDate: String?,
    val marketAreaId: Int,
    val vehicleId: Int,
    val note: String?,
    val personnel: List<NewPlanPersonnel>,
    val products: List<NewPlanProduct>,
    val kasbon: List<NewPlanKasbon>,
)

data class NewPlanPersonnel(val employeeId: Int, val position: String)

data class NewPlanProduct(val productId: Int, val qty: Int)

data class NewPlanKasbon(val typeId: Int, val price: Long, val qty: Int)

data class PendingPlanStatus(
    val id: String,
    val planId: Int,
    val status: String,
    val failedMessage: String?,
)

data class PlanUpdate(
    val invoiceDate: String,
    val departDate: String,
    val returnDate: String?,
    val marketAreaId: Int,
    val vehicleId: Int,
    val note: String?,
)

sealed interface UpdatePlanOutcome {
    data class Updated(val plan: Plan) : UpdatePlanOutcome
    data object Queued : UpdatePlanOutcome
}

data class PendingPlanUpdate(
    val id: String,
    val planId: Int,
    val failedMessage: String?,
)

object PlanStatus {
    const val DRAFT = "DRAFT"
    const val APPROVED = "DISETUJUI"
    const val LOADING = "LOADING"
    const val COMPLETE = "KOMPLIT"
    const val CANCELLED = "BATAL"

    val selectable = listOf(DRAFT, APPROVED, LOADING, COMPLETE, CANCELLED)
}

fun Plan.displayStatus(pending: List<PendingPlanStatus>): String =
    pending.firstOrNull { it.planId == id && it.failedMessage == null }?.status ?: status

fun deliveredStatuses(before: List<PendingPlanStatus>, after: List<PendingPlanStatus>): List<PendingPlanStatus> =
    before.filter { p -> p.failedMessage == null && after.none { it.id == p.id } }

fun Plan.withDelivered(delivered: List<PendingPlanStatus>): Plan =
    delivered.firstOrNull { it.planId == id }?.let { copy(status = it.status) } ?: this
