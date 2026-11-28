package com.example.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.DownloadRecordEntity
import com.example.database.LocalSavedApplicationEntity
import com.example.models.BoardNotice
import com.example.network.ConnectivityObserver
import com.example.repository.AppPreferences
import com.example.repository.BiseContentRepository
import com.example.repository.PreferencesRepository
import com.example.utils.RewardedAdManager
import com.example.utils.RewardedAdStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val contentRepo = BiseContentRepository(application)
    private val prefsRepo = PreferencesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)

    val isOnline: StateFlow<Boolean> = connectivityObserver.isConnectedFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = connectivityObserver.isCurrentlyConnected()
        )

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppPreferences()
        )

    val notices: StateFlow<List<BoardNotice>> = contentRepo.noticesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val bookmarkedIds: StateFlow<Set<String>> = contentRepo.bookmarkedIdsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptySet()
        )

    val downloadHistory: StateFlow<List<DownloadRecordEntity>> = contentRepo.downloadHistoryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val savedApplications: StateFlow<List<LocalSavedApplicationEntity>> =
        contentRepo.savedApplicationsFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val rewardedAdStatus: StateFlow<RewardedAdStatus> = RewardedAdManager.status

    init {
        viewModelScope.launch {
            contentRepo.ensureSeeded()
            if (connectivityObserver.isCurrentlyConnected()) {
                refreshNotices(silent = true)
            }
        }
    }

    fun refreshNotices(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _syncError.value = null
            val result = contentRepo.refreshFromOfficialPortal()
            _isRefreshing.value = false
            result.onSuccess { liveCount ->
                if (!silent) {
                    _snackbarMessage.value = if (liveCount > 0) {
                        "Synced $liveCount live links from BISE Sargodha portal"
                    } else {
                        "Portal reachable; showing official board directory"
                    }
                }
            }.onFailure { err ->
                if (!silent) {
                    _syncError.value = err.localizedMessage ?: "Unable to reach official portal"
                }
            }
        }
    }

    fun toggleBookmark(notice: BoardNotice) {
        viewModelScope.launch {
            val isCurrentlySaved = notice.id in bookmarkedIds.value
            contentRepo.toggleBookmark(notice, isCurrentlySaved)
            _snackbarMessage.value = if (isCurrentlySaved) {
                "Removed from Saved Notices"
            } else {
                "Saved notice offline"
            }
        }
    }

    fun downloadPdfOrNotify(
        title: String,
        categoryLabel: String,
        url: String,
        onRequirePortalFallback: (String, String) -> Unit
    ) {
        viewModelScope.launch {
            val result = contentRepo.downloadAndRecordDocument(title, categoryLabel, url)
            result.onSuccess { file: File ->
                _snackbarMessage.value = "Downloaded: ${file.name}"
            }.onFailure { err ->
                val msg = err.localizedMessage.orEmpty()
                if (msg.contains("webpage", ignoreCase = true)) {
                    onRequirePortalFallback(title, url)
                } else {
                    _snackbarMessage.value = msg.ifBlank { "Unable to download file directly" }
                }
            }
        }
    }

    fun deleteDownloadRecord(id: Long) {
        viewModelScope.launch {
            contentRepo.deleteDownloadRecord(id)
            _snackbarMessage.value = "Removed from download history"
        }
    }

    fun saveApplicationReference(
        applicationNumber: String,
        serviceType: String,
        candidateName: String,
        notes: String
    ) {
        if (applicationNumber.isBlank()) {
            _snackbarMessage.value = "Enter a valid Application or Form Number"
            return
        }
        viewModelScope.launch {
            contentRepo.saveLocalApplication(applicationNumber, serviceType, candidateName, notes)
            _snackbarMessage.value = "Application reference saved locally"
        }
    }

    fun deleteApplicationReference(applicationNumber: String) {
        viewModelScope.launch {
            contentRepo.deleteLocalApplication(applicationNumber)
            _snackbarMessage.value = "Removed saved application reference"
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setPreferredLanguage(lang: String) {
        viewModelScope.launch {
            prefsRepo.setPreferredLanguage(lang)
            _snackbarMessage.value = if (lang == "ur") {
                "Urdu localization preference saved (English UI active; bilingual labels enabled where supported)"
            } else {
                "Preferred language set to English"
            }
        }
    }

    fun updateNotificationPref(keyName: String, enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateNotificationPreference(keyName, enabled) }
    }

    fun saveRecentRollNumber(roll: String) {
        viewModelScope.launch { prefsRepo.setRecentRollNumber(roll) }
    }

    fun reloadRewardedAd() {
        RewardedAdManager.loadAd(getApplication())
    }

    fun onRewardEarned(amount: Int, type: String) {
        viewModelScope.launch {
            prefsRepo.recordAdRewardEarned(amount)
            val label = if (type.isNotBlank()) type else "Study Credit"
            _snackbarMessage.value = "Reward earned (+$amount $label)! Exam Day Checklist unlocked."
        }
    }

    fun showAdMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearSyncError() {
        _syncError.value = null
    }
}
