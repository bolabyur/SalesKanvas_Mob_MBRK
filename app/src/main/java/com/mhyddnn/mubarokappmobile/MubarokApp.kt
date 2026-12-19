package com.mhyddnn.mubarokappmobile

import android.app.Application
import androidx.work.ExistingWorkPolicy
import com.mhyddnn.mubarokappmobile.core.sync.SyncScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/** Entry point Hilt untuk seluruh object graph aplikasi. */
@HiltAndroidApp
class MubarokApp : Application() {

    @Inject lateinit var syncScheduler: SyncScheduler

    override fun onCreate() {
        super.onCreate()
        // EXPERIMENT: tunda scheduling sampai MainActivity siap
        // syncScheduler.schedule(ExistingWorkPolicy.KEEP)
        // REVERT: uncomment baris di atas untuk restore scheduling startup awal
    }
}
