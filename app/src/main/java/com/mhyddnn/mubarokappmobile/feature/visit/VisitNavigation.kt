package com.mhyddnn.mubarokappmobile.feature.visit

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.mhyddnn.mubarokappmobile.feature.visit.ui.VisitDetailScreen
import com.mhyddnn.mubarokappmobile.feature.visit.ui.VisitFormScreen
import com.mhyddnn.mubarokappmobile.feature.visit.ui.VisitListScreen
import kotlinx.serialization.Serializable

object VisitRoutes {
    @Serializable data object VisitList
    @Serializable data object VisitCreate
    @Serializable data class VisitDetail(val id: Int)
}

fun NavGraphBuilder.visitGraph(navController: NavHostController) {
    val onBack: () -> Unit = { navController.popBackStack() }

    composable<VisitRoutes.VisitList> {
        VisitListScreen(
            onVisitClick = { navController.navigate(VisitRoutes.VisitDetail(it)) },
            onAddClick = { navController.navigate(VisitRoutes.VisitCreate) },
            onBack = onBack,
        )
    }
    composable<VisitRoutes.VisitCreate> {
        VisitFormScreen(
            onCreated = { id ->
                navController.navigate(VisitRoutes.VisitList) {
                    popUpTo<VisitRoutes.VisitList> { inclusive = true }
                }
                navController.navigate(VisitRoutes.VisitDetail(id))
            },
            onQueued = onBack,
            onBack = onBack,
        )
    }
    composable<VisitRoutes.VisitDetail> {
        VisitDetailScreen(onBack = onBack)
    }
}