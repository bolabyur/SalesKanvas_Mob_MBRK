package com.mhyddnn.mubarokappmobile.feature.visit.data

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.mhyddnn.mubarokappmobile.core.common.Page
import com.mhyddnn.mubarokappmobile.core.network.Meta
import com.mhyddnn.mubarokappmobile.core.sync.SyncQueueEntity
import com.mhyddnn.mubarokappmobile.feature.visit.domain.*

data class VisitPageDto(
    val items: List<VisitDto>? = null,
    val meta: Meta? = null,
)

data class VisitDto(
    val id: Int,
    @SerializedName("store_name") val storeName: String? = null,
    @SerializedName("visit_date") val visitDate: String? = null,
    val status: String? = null,
    val note: String? = null,
    val marketArea: VisitOptionDto? = null,
)

data class VisitOptionDto(
    val id: Int,
    val name: String? = null,
)

data class VisitMasterCacheDto(
    val marketAreas: List<VisitOptionDto>? = null,
)

data class CreateVisitRequest(
    @SerializedName("store_name") val storeName: String,
    @SerializedName("visit_date") val visitDate: String,
    @SerializedName("market_area_id") val marketAreaId: Int,
    val note: String? = null,
)

fun VisitPageDto.toPage(): Page<VisitDto> {
    val list = items.orEmpty()
    return Page(
        items = list,
        page = meta?.page ?: 1,
        limit = meta?.limit ?: list.size,
        total = meta?.total ?: list.size,
        totalPages = meta?.totalPages ?: 1,
    )
}

fun VisitDto.toDomain(): Visit = Visit(
    id = id,
    storeName = storeName.orEmpty(),
    visitDate = visitDate?.take(10).orEmpty(),
    status = status.orEmpty(),
    note = note,
    marketArea = marketArea?.name,
)

fun VisitMasterCacheDto.toDomain(offlineMessage: String? = null) = VisitMasterData(
    marketAreas = marketAreas.orEmpty().map { VisitOption(it.id, it.name ?: "#${it.id}") },
    offlineMessage = offlineMessage,
)

fun NewVisit.toRequest() = CreateVisitRequest(storeName, visitDate, marketAreaId, note)

private val gson = Gson()

fun SyncQueueEntity.toPendingVisit(): PendingVisit {
    val req = gson.fromJson(body, CreateVisitRequest::class.java)
    return PendingVisit(
        id = id,
        storeName = req.storeName,
        visitDate = req.visitDate,
        failedMessage = error.takeIf { status == SyncQueueEntity.STATUS_FAILED },
    )
}