## 🎯 Status Keseluruhan Mobile (Android)

| Komponen | Status | Progress | Catatan |
|----------|--------|----------|---------|
| **Core Architecture** | ✅ Selesai | 100% | DI (Hilt), database (Room), network (Retrofit), sync system |
| **Auth & Navigation** | ✅ Selesai | 100% | Login, token refresh, routing, 4 feature graphs |
| **Design System** | ✅ Selesai | 100% | 40+ composable components (navigation, inputs, status chips) |
| **Plan Feature** | ✅ Selesai | 100% | CRUD plan, offline sync, status workflow |
| **Visit Feature** | ✅ Selesai | 100% | CRUD visit, offline sync |
| **Invoice Outlet Feature** | ✅ Selesai | 100% | CRUD invoice, filtering, form validation |
| **Dashboard Menu** | ✅ Diperbaiki | 100% | Semua stub diarahkan ke UnderDevelopment (non-circular) |
| **Sales Canvas Hub** | ⚠️ Parsial | ~33% | 3 placeholder screens (Penjualan, Retur, Tagihan) |
| **Master Data Screens** | ❌ Belum | 0% | Karyawan, kendaraan, produk, outlet, etc. |
| **Report Feature** | ❌ Belum | 0% | Laporan & summary |
| **Bug Fixes** | ✅ Diperbaiki | 100% | AppBottomSheet onClick kosong dihapus |

---

## 📱 Implementasi Fitur Terverifikasi

### Core (Terimplementasi)
- ✅ `AppDatabase.kt` — Room database dengan migration v1–v7
- ✅ `NetworkModule.kt` — Retrofit + OkHttp interceptor (auth, token refresh, server URL override)
- ✅ `SyncQueue.kt` + `SyncWorker` — offline queue + WorkManager sync
- ✅ `SessionManager.kt` — token storage, user profile caching
- ✅ `AppNavHost.kt` — navigation composable dengan NavHostController + UnderDevelopment route
- ✅ `Routes.kt` — routing graph dengan Auth, Home, Profile, UnderDevelopment

### Auth (Terimplementasi)
- ✅ `LoginScreen.kt` — form login, server URL dialog, loading state
- ✅ `LoginViewModel.kt` — handle login call, error, validation
- ✅ `AuthRepositoryImpl.kt` — API call login, refresh token, me
- ✅ `TokenStore.kt` — secure storage access/refresh token
- ✅ `TokenAuthenticator.kt` — auto-refresh token pada 401

### UI Components (Terimplementasi)
- 40+ file di `core/designsystem/`:
  - `AppBottomSheet` — fixed: onClick kosong dihapus (hanya backdrop yang dismiss)
  - `AppSpinner`, `AppSkeleton`, `AppDatePicker`
  - `StatusChip` (untuk status Plan: DRAFT, DISETUJUI, LOADING, KOMPLIT, BATAL, REVISI)
  - `ProductLineItem`, `SectionCard`, `RefreshableBox`, `StateViews`
  - `SyncStatusIndicator` (online/offline/syncing indicator)

### Plan Feature (Terimplementasi Lengkap)
**Data layer:**
- ✅ `PlanApi.kt` — GET/POST/PATCH endpoint sesuai dokumentasi BE
- ✅ `PlanRepositoryImpl.kt` — cache + remote dengan offline queue
- ✅ `PlanDto.kt` — mapping response ke domain model

**UI layer:**
- ✅ `PlanListScreen.kt` — daftar plan dengan filter (status, tanggal, market area)
- ✅ `PlanFormScreen.kt` — form create/edit dengan personil, produk, kasbon material
- ✅ `PlanDetailScreen.kt` — detail plan dengan timeline, tombol revisi/ubah status
- ✅ `PlanStatusUi.kt` — UI helper untuk status chip dan status action

**Sync:** Plan create/edit masuk sync queue → dikirim saat online.

### Visit Feature (Terimplementasi Lengkap)
- ✅ `VisitApi.kt` — CRUD visit
- ✅ `VisitListScreen.kt` — daftar visit dengan filter outlet, tanggal
- ✅ `VisitFormScreen.kt` — form visit dengan produk terjual, foto
- ✅ `VisitDetailScreen.kt` — detail visit dengan foto galeri

### Invoice Outlet Feature (Terimplementasi Lengkap)
- ✅ `InvoiceOutletApi.kt` — CRUD invoice
- ✅ `InvoiceOutletListScreen.kt` — daftar invoice dengan filter status, outlet
- ✅ `InvoiceOutletFormScreen.kt` — form invoice dengan item picker bottom sheet
- ✅ `InvoiceOutletDetailScreen.kt` — detail invoice dengan status timeline
- ✅ `InvoiceFilterBottomSheet.kt` — filter dialog
- ✅ `InvoiceItemPickerBottomSheet.kt` — pilih produk dengan qty

### Profile (Terimplementasi)
- ✅ `ProfileScreen.kt` — tampilkan user info, tombol logout
- ✅ `ProfileViewModel.kt` — load user profile dari cache/API

---

## ⚠️ Fitur Parsial / Stub

### Dashboard Menu (Diperbaiki)
**Sebelum:** 15/44 menu stub mengarah ke `Routes.Home` (circular navigation).  
**Sesudah:** Semua stub mengarah ke `Routes.UnderDevelopment` dengan pesan "Menu dalam pengembangan".  

**Menu yang masih placeholder (19 menu):**
- BON Barang, Loading, Unloading, Pembayaran, Retur Outlet, Retur Kanvas, Disposal Barang, Settlement
- Master data (9 menu): Karyawan, Kendaraan, Market Area, Produk, Tipe Harga, Outlet, Gudang Utama, Gudang Retur, Batch
- Summary & Laporan

**Risiko teratasi:** Tidak ada circular navigation, user melihat pesan jelas bahwa menu belum tersedia.

### Sales Canvas Hub Placeholder
File: `SalesCanvasScreen.kt` lines 54–62  
3 tab placeholder:

1. **Penjualan** — `SalesCanvasPlaceholderScreen("Penjualan")`
2. **Retur** — `SalesCanvasPlaceholderScreen("Retur")`
3. **Tagihan** — `SalesCanvasPlaceholderScreen("Tagihan")`

**Status:** UI shell saja, belum logika transaksi.

### DashboardScreen Relogin Notice
File: `DashboardScreen.kt` lines 51–53  
TODO: implement notice ketika session habis:

```kotlin
// TODO: Show relogin notice when session expires
// LaunchedEffect(sessionExpired) { showReloginDialog() }
```

---

## ✅ Bug & Issue Teridentifikasi (Diperbaiki)

### 1. AppBottomSheet onClick kosong (FIXED)
**Lokasi:** `AppBottomSheet.kt:49`  
**Sebelum:** `onClick = {}` di Column menyebabkan klik konten sheet tidak ada respons.  
**Sesudah:** Hapus `.clickable` dari Column, hanya backdrop yang memiliki onClick untuk dismiss.  
**Impact:** Klik konten sheet tidak menutup sheet, sesuai pola Material Design.

### 2. Stub menu circular navigation (FIXED)
**Lokasi:** `DashboardMenu.kt` lines 21–44  
**Sebelum:** `Routes.Home` → DashboardScreen → navigasi circular.  
**Sesudah:** `Routes.UnderDevelopment` → EmptyView dengan pesan "Menu dalam pengembangan".  
**Impact:** User tidak stuck di circular loop, mendapat feedback jelas.

### 3. Placeholder strings hardcoded
**Lokasi:** Beberapa file menggunakan "Cari…", "Pilih…", "Tidak ada data" langsung di string.  
**Status:** Masih ada, belum diambil dari `strings.xml`.  
**Impact:** Tidak support localization, low priority.

### Risiko Desain (Masih Ada)
4. **Sync conflict handling minimal**
   - `SyncQueue` hanya queue FIFO, tidak handle edit conflict (last write wins)
   - **Dampak:** Data override tanpa warning jika dua device edit sama record offline

5. **Offline photo storage belum di-handle**
   - `VisitFormScreen` bisa ambil foto, tetapi belum ada upload retry mechanism
   - **Dampak:** Foto hilang jika sync gagal

---

## 🧪 Testing Coverage

### Unit Tests (Teridentifikasi)
- `SyncQueueTest.kt` — test queue order, retry logic
- `PlanFormViewModelTest.kt` — test form validation, submit
- `PlanDtoTest.kt` — test mapping API response ke domain
- `TokenStoreTest.kt` — test token storage/retrieval
- `UserSessionTest.kt` — test session expiration

### AndroidTest
- `MigrationTest.kt` — test Room database migration v1→v7

**Coverage:** ~20+ `@Test` annotation ditemukan. Tidak ada test untuk UI composables.

---

## 📸 Halaman untuk Screenshot UI/UX Review (Mobile)

### Prioritas Tinggi (Flow Utama)
1. `LoginScreen` — form login, error state, server URL dialog
2. `DashboardScreen` — home dengan 44 menu grid (tampilkan stub)
3. `PlanListScreen` — daftar plan dengan filter chip
4. `PlanFormScreen` — form buat plan (personil, produk, kasbon)
5. `PlanDetailScreen` — detail plan dengan timeline status
6. `VisitListScreen` — daftar visit
7. `VisitFormScreen` — form visit dengan foto picker
8. `InvoiceOutletListScreen` — daftar invoice dengan filter
9. `InvoiceOutletFormScreen` — form invoice dengan item picker bottom sheet
10. `ProfileScreen` — profile user + logout
11. `UnderDevelopmentScreen` — placeholder dengan pesan "Menu dalam pengembangan"

### Prioritas Sedang (Stub/Placeholder)
12. `SalesCanvasScreen` — hub dengan 3 tab placeholder (Penjualan, Retur, Tagihan)
13. `DashboardMenu` navigation — screenshot menu grid lengkap 44 item
14. Error state screens (network error, empty list, loading skeleton)

### Screenshot Checklist per Halaman
- [ ] Light theme
- [ ] Dark theme (jika ada)
- [ ] Empty state (no data)
- [ ] Loading state (skeleton)
- [ ] Error state (network error)
- [ ] Form validation error
- [ ] Success state (data terisi)
- [ ] Bottom sheet / dialog terbuka

---

## 🎯 Prioritas Berikutnya (Mobile)

### High Priority (Sisa)
1. **Implement Sales Canvas subfeatures** — Penjualan, Retur, Tagihan screens (ganti placeholder dengan logika transaksi)
2. **Add conflict resolution** — sync queue handle edit conflict (timestamp/version)

### Medium Priority
3. **Master data screens** — karyawan, kendaraan, produk, outlet (CRUD + offline)
4. **Localization** — pindah hardcoded strings ke `strings.xml`
5. **Photo upload retry** — handle foto sync failure dengan retry queue
6. **Testing UI** — tambah `@Composable` test untuk screen utama

### Low Priority
7. **Report feature** — laporan summary, chart (butuh BE endpoint)
8. **Print support** — generate PDF untuk invoice (lewat share intent)
9. **Biometric login** — optional fingerprint/face unlock
10. **Deep linking** — handle URL deep link ke plan/visit detail

---

## 🔧 Build & Run

**Environment:**
- Min SDK 24 (Android 7.0)
- Target SDK 35 (Android 15)
- Kotlin 1.9.24, Compose Compiler 1.5.14
- Java 17

**Dependencies utama:**
- Retrofit + OkHttp (network)
- Room (database)
- Hilt (DI)
- WorkManager (background sync)
- Compose UI
- Lucide Icons (icon pack)

**Local dev config:** `build.gradle.kts` → `BuildConfig.SKIP_LOGIN = false`  
**API base URL:** `http://10.0.2.2:53103/api/` (local emulator)

**Perintah verifikasi:**
```bash
./gradlew assembleDebug      # build debug APK
./gradlew test               # run unit tests
./gradlew connectedDebugAndroidTest  # run instrumented tests
```

---

## 📌 Catatan Tambahan

### File Penting
- `app/src/main/java/com/mhyddnn/mubarokappmobile/MubarokApp.kt` — entry point aplikasi
- `app/src/main/java/com/mhyddnn/mubarokappmobile/core/navigation/Routes.kt` — semua route (termasuk UnderDevelopment)
- `app/src/main/java/com/mhyddnn/mubarokappmobile/core/sync/SyncQueue.kt` — offline sync engine
- `app/src/main/AndroidManifest.xml` — permissions, network config

### Perubahan Terbaru (14 Desember 2026)
1. **Tambah route `Routes.UnderDevelopment`** — untuk menu stub
2. **Update `DashboardMenu.kt`** — ganti `Routes.Home` dengan `Routes.UnderDevelopment` untuk 19 menu
3. **Update `AppNavHost.kt`** — tambah composable UnderDevelopment yang menampilkan EmptyView
4. **Fix `AppBottomSheet.kt`** — hapus `onClick = {}` yang tidak perlu di Column

### Risiko Teridentifikasi (Masih Ada)
1. **Sync race condition** — dua device edit sama record offline → data loss
2. **Token refresh loop** — jika refresh token invalid, tidak ada logout auto
3. **Photo storage leak** — foto temporary tidak dibersihkan setelah sync
4. **Placeholder hardcoded strings** — tidak support localization

---

**Progress diperbarui per 14 Desember 2026.**

