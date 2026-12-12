package com.mhyddnn.mubarokappmobile.feature.invoice_outlet

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.ui.*
import kotlinx.serialization.Serializable

object InvoiceOutletRoutes {
    @Serializable data object InvoiceOutletList
    @Serializable data object InvoiceOutletCreate
    @Serializable data class InvoiceOutletDetail(val id: Int)
}

fun NavGraphBuilder.invoiceOutletGraph(navController: NavHostController) {
    val onBack: () -> Unit = { navController.popBackStack() }

    composable<InvoiceOutletRoutes.InvoiceOutletList> {
        InvoiceOutletListScreen(
            onInvoiceClick = { navController.navigate(InvoiceOutletRoutes.InvoiceOutletDetail(it)) },
            onAddClick = { navController.navigate(InvoiceOutletRoutes.InvoiceOutletCreate) },
            onBack = onBack,
        )
    }
    composable<InvoiceOutletRoutes.InvoiceOutletCreate> {
        InvoiceOutletFormScreen(
            onCreated = { id -> navController.navigate(InvoiceOutletRoutes.InvoiceOutletDetail(id)) { popUpTo<InvoiceOutletRoutes.InvoiceOutletList> { inclusive = true } } },
            onQueued = onBack,
            onBack = onBack,
        )
    }
    composable<InvoiceOutletRoutes.InvoiceOutletDetail> {
        InvoiceOutletDetailScreen(onBack = onBack)
    }
}