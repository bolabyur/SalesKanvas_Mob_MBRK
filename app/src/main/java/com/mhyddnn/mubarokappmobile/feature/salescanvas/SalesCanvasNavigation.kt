package com.mhyddnn.mubarokappmobile.feature.salescanvas

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.InvoiceOutletRoutes
import kotlinx.serialization.Serializable
import com.mhyddnn.mubarokappmobile.feature.plan.ui.PlanDetailScreen
import com.mhyddnn.mubarokappmobile.feature.plan.ui.PlanEditScreen
import com.mhyddnn.mubarokappmobile.feature.plan.ui.PlanFormScreen
import com.mhyddnn.mubarokappmobile.feature.plan.ui.PlanListScreen
import com.mhyddnn.mubarokappmobile.feature.salescanvas.ui.SalesCanvasPlaceholderScreen
import com.mhyddnn.mubarokappmobile.feature.salescanvas.ui.SalesCanvasScreen

object SalesCanvasRoutes {
    @Serializable data object Hub
    @Serializable data object Plan
    @Serializable data object PlanCreate
    /** Dibaca `PlanDetailViewModel` lewat `SavedStateHandle.toRoute()`. */
    @Serializable data class PlanDetail(val id: Int)
    /** Dibaca `PlanEditViewModel` lewat `SavedStateHandle.toRoute()`. */
    @Serializable data class PlanEdit(val id: Int)
    @Serializable data object Sale
    @Serializable data object Return
    @Serializable data object Billing
}

/**
 * Semua layar Sales Kanvas. Didaftarkan di `AppNavHost`.
 */
fun NavGraphBuilder.salesCanvasGraph(navController: NavHostController) {
    val onBack: () -> Unit = { navController.popBackStack() }

    composable<SalesCanvasRoutes.Hub> {
        SalesCanvasScreen(onMenuClick = { navController.navigate(it) }, onBack = onBack)
    }
    composable<SalesCanvasRoutes.Plan> {
        PlanListScreen(
            onPlanClick = { navController.navigate(SalesCanvasRoutes.PlanDetail(it)) },
            onAddClick = { navController.navigate(SalesCanvasRoutes.PlanCreate) },
            onBack = onBack,
        )
    }
    composable<SalesCanvasRoutes.PlanCreate> {
        PlanFormScreen(
            onCreated = { id ->
                navController.navigate(SalesCanvasRoutes.Plan) {
                    popUpTo<SalesCanvasRoutes.Plan> { inclusive = true }
                }
                navController.navigate(SalesCanvasRoutes.PlanDetail(id))
            },
            onQueued = onBack,
            onBack = onBack,
        )
    }
    composable<SalesCanvasRoutes.PlanDetail> {
        PlanDetailScreen(
            onBack = onBack,
            onEdit = { id -> navController.navigate(SalesCanvasRoutes.PlanEdit(id)) },
        )
    }
    composable<SalesCanvasRoutes.PlanEdit> {
        PlanEditScreen(
            onSaved = { id ->
                navController.navigate(SalesCanvasRoutes.PlanDetail(id)) {
                    popUpTo<SalesCanvasRoutes.PlanDetail> { inclusive = true }
                }
            },
            onQueued = onBack,
            onBack = onBack,
        )
    }
    composable<SalesCanvasRoutes.Sale> {
        SalesCanvasPlaceholderScreen(title = "Penjualan", onBack = onBack)
    }
    composable<SalesCanvasRoutes.Return> {
        SalesCanvasPlaceholderScreen(title = "Retur", onBack = onBack)
    }
    composable<SalesCanvasRoutes.Billing> {
        LaunchedEffect(Unit) {
            navController.navigate(InvoiceOutletRoutes.InvoiceOutletList) {
                popUpTo<SalesCanvasRoutes.Billing> { inclusive = true }
            }
        }
    }
}