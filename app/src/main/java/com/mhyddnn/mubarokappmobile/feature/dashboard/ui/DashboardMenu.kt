package com.mhyddnn.mubarokappmobile.feature.dashboard.ui

import androidx.annotation.DrawableRes
import com.composables.icons.lucide.R as LucideR
import com.mhyddnn.mubarokappmobile.core.navigation.Routes
import com.mhyddnn.mubarokappmobile.feature.salescanvas.SalesCanvasRoutes
import com.mhyddnn.mubarokappmobile.feature.invoice_outlet.InvoiceOutletRoutes

data class DashboardMenu(
    val id: String,
    val title: String,
    @DrawableRes val iconRes: Int,
    val route: Any,
    val requiredPermission: String? = null,
    val section: String = "Transaksi"
)

val dashboardMenus: List<DashboardMenu> = listOf(
    // Transaksi
    DashboardMenu("plan", "Sales Kanvas Plan", LucideR.drawable.lucide_ic_calendar_check, SalesCanvasRoutes.Plan),
    DashboardMenu("kunjungan", "Kunjungan Sales", LucideR.drawable.lucide_ic_map_pin, Routes.Home),
    DashboardMenu("bon", "BON Barang", LucideR.drawable.lucide_ic_clipboard_list, Routes.Home),
    DashboardMenu("loading", "Loading", LucideR.drawable.lucide_ic_package_plus, Routes.Home),
    DashboardMenu("unloading", "Unloading", LucideR.drawable.lucide_ic_package_minus, Routes.Home),
    DashboardMenu("invoice", "Invoice", LucideR.drawable.lucide_ic_file_text, InvoiceOutletRoutes.InvoiceOutletList),
    DashboardMenu("pembayaran", "Pembayaran", LucideR.drawable.lucide_ic_credit_card, Routes.Home),
    DashboardMenu("retur_outlet", "Retur Outlet", LucideR.drawable.lucide_ic_rotate_ccw, Routes.Home),
    DashboardMenu("retur_kanvas", "Retur Kanvas", LucideR.drawable.lucide_ic_undo_2, Routes.Home),
    DashboardMenu("disposal", "Disposal Barang", LucideR.drawable.lucide_ic_trash_2, Routes.Home),
    DashboardMenu("settlement", "Settlement", LucideR.drawable.lucide_ic_wallet, Routes.Home),

    // Master
    DashboardMenu("karyawan", "Karyawan", LucideR.drawable.lucide_ic_users, Routes.Home, section = "Master"),
    DashboardMenu("kendaraan", "Kendaraan", LucideR.drawable.lucide_ic_truck, Routes.Home, section = "Master"),
    DashboardMenu("market_area", "Market Area", LucideR.drawable.lucide_ic_map, Routes.Home, section = "Master"),
    DashboardMenu("produk", "Produk", LucideR.drawable.lucide_ic_box, Routes.Home, section = "Master"),
    DashboardMenu("tipe_harga", "Tipe Harga", LucideR.drawable.lucide_ic_tag, Routes.Home, section = "Master"),
    DashboardMenu("outlet", "Outlet / Toko", LucideR.drawable.lucide_ic_store, Routes.Home, section = "Master"),
    DashboardMenu("gudang_utama", "Gudang Utama", LucideR.drawable.lucide_ic_warehouse, Routes.Home, section = "Master"),
    DashboardMenu("gudang_retur", "Gudang Retur", LucideR.drawable.lucide_ic_archive, Routes.Home, section = "Master"),
    DashboardMenu("batch", "Batch & Expired", LucideR.drawable.lucide_ic_calendar_clock, Routes.Home, section = "Master"),

    // Laporan
    DashboardMenu("summary", "Summary & Laporan", LucideR.drawable.lucide_ic_file_text, Routes.Home, section = "Laporan")
)