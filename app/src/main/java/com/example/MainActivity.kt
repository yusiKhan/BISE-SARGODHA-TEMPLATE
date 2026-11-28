package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.navigation.BiseAppShell
import com.example.navigation.BiseRoutes
import com.example.presentation.screens.SplashOverlay
import com.example.presentation.viewmodel.MainViewModel
import com.example.ui.theme.BiseSargodhaTheme
import com.example.utils.RewardedAdManager
import com.example.utils.attemptAutoSignIn
import com.example.utils.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RewardedAdManager.initialize(this)

        val initialDeepLink = parseDeepLink(intent)

        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
            val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
            val notices by mainViewModel.notices.collectAsStateWithLifecycle()
            val bookmarkedIds by mainViewModel.bookmarkedIds.collectAsStateWithLifecycle()
            val downloadHistory by mainViewModel.downloadHistory.collectAsStateWithLifecycle()
            val savedApplications by mainViewModel.savedApplications.collectAsStateWithLifecycle()
            val isRefreshing by mainViewModel.isRefreshing.collectAsStateWithLifecycle()
            val snackbarMessage by mainViewModel.snackbarMessage.collectAsStateWithLifecycle()
            val syncError by mainViewModel.syncError.collectAsStateWithLifecycle()
            val rewardedAdStatus by mainViewModel.rewardedAdStatus.collectAsStateWithLifecycle()

            val auth = remember { Firebase.auth }
            val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

            val scope = rememberCoroutineScope()
            val credentialManager = remember { CredentialManager.create(this) }

            var showSplash by remember { mutableStateOf(true) }
            var pendingDeepLink by remember { mutableStateOf(initialDeepLink) }

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onUnauthenticated = {},
                    scope = scope
                )
                delay(650)
                showSplash = false
            }

            BiseSargodhaTheme(darkTheme = preferences.darkMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BiseAppShell(
                        viewModel = mainViewModel,
                        currentUser = currentUser,
                        isOnline = isOnline,
                        preferences = preferences,
                        notices = notices,
                        bookmarkedIds = bookmarkedIds,
                        downloadHistory = downloadHistory,
                        savedApplications = savedApplications,
                        isRefreshing = isRefreshing,
                        snackbarMessage = snackbarMessage,
                        syncError = syncError,
                        rewardedAdStatus = rewardedAdStatus,
                        deepLinkDestination = pendingDeepLink,
                        onDeepLinkConsumed = { pendingDeepLink = null }
                    )

                    SplashOverlay(visible = showSplash)
                }
            }
        }
    }

    private fun parseDeepLink(intent: Intent?): String? {
        val data = intent?.data ?: return null
        if (data.scheme != "bisesargodha") return null
        return when (data.path?.trim('/')) {
            "results" -> BiseRoutes.RESULTS
            "services" -> BiseRoutes.SERVICES
            "verification" -> BiseRoutes.VERIFICATION
            "track" -> BiseRoutes.TRACK_APPLICATION
            "notices" -> BiseRoutes.NOTICES
            "downloads" -> BiseRoutes.DOWNLOADS
            "contact" -> BiseRoutes.CONTACT
            else -> BiseRoutes.HOME
        }
    }
}
