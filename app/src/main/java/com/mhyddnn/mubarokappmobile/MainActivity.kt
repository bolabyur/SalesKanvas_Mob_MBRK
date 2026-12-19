package com.mhyddnn.mubarokappmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.ExistingWorkPolicy
import com.mhyddnn.mubarokappmobile.core.datastore.ThemeMode
import com.mhyddnn.mubarokappmobile.core.designsystem.LoadingView
import com.mhyddnn.mubarokappmobile.core.designsystem.SyncStatusIndicator
import com.mhyddnn.mubarokappmobile.core.navigation.AppNavHost
import com.mhyddnn.mubarokappmobile.core.navigation.Routes
import com.mhyddnn.mubarokappmobile.core.sync.SyncScheduler
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.mhyddnn.mubarokappmobile.ui.theme.MubarokAppTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.compose.jindong.JindongProvider
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var syncScheduler: SyncScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // EXPERIMENT: schedule sync work setelah Activity siap, bukan di Application.onCreate()
        // REVERT: hapus baris ini dan restore MubarokApp.schedule() untuk kembali ke startup awal
        syncScheduler.schedule(ExistingWorkPolicy.KEEP)
        
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val loggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
            }

            MubarokAppTheme(darkTheme = darkTheme) {
                JindongProvider { // <-- Wajib untuk AppHaptic
                    Box(modifier = Modifier.fillMaxSize().background(AppTheme.colors.background)) {
                        when {
                            themeMode == null || loggedIn == null -> LoadingView()
                            loggedIn == true -> Column(modifier = Modifier.fillMaxSize()) {
                                SyncStatusIndicator()
                                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                    AppNavHost(
                                        startDestination = Routes.Home,
                                        isDarkTheme = darkTheme
                                    )
                                }
                            }
                            else -> AppNavHost(
                                startDestination = Routes.Login,
                                isDarkTheme = darkTheme
                            )
                        }
                    }
                }
            }
        }
    }
}
