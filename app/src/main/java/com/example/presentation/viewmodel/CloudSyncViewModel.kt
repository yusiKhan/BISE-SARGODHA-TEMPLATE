package com.example.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.BoardNotice
import com.example.models.SavedApplicationCloud
import com.example.models.SavedNoticeCloud
import com.example.models.UiState
import com.example.models.UserProfile
import com.example.repository.FirestoreUserRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class CloudSyncViewModel(
    private val repository: FirestoreUserRepository,
    private val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load cloud profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val savedNoticesState: StateFlow<UiState<List<SavedNoticeCloud>>> =
        repository.observeSavedNotices(currentUserId)
            .map<List<SavedNoticeCloud>, UiState<List<SavedNoticeCloud>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing saved notices", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load cloud notices"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val savedApplicationsState: StateFlow<UiState<List<SavedApplicationCloud>>> =
        repository.observeSavedApplications(currentUserId)
            .map<List<SavedApplicationCloud>, UiState<List<SavedApplicationCloud>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing saved applications", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load cloud applications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _operationMessage = MutableStateFlow<String?>(null)
    val operationMessage: StateFlow<String?> = _operationMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun saveProfile(
        fullName: String,
        email: String,
        mobileNumber: String?,
        preferredLanguage: String,
        notifyResults: Boolean,
        notifyAdmissions: Boolean,
        notifyDateSheets: Boolean,
        notifyRollSlips: Boolean,
        notifyPressReleases: Boolean,
        notifyTenders: Boolean
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.upsertProfile(
                fullName = fullName,
                email = email,
                mobileNumber = mobileNumber,
                preferredLanguage = preferredLanguage,
                notifyResults = notifyResults,
                notifyAdmissions = notifyAdmissions,
                notifyDateSheets = notifyDateSheets,
                notifyRollSlips = notifyRollSlips,
                notifyPressReleases = notifyPressReleases,
                notifyTenders = notifyTenders
            )
            _isSaving.value = false
            _operationMessage.value = res.fold(
                onSuccess = { "Cloud profile updated" },
                onFailure = { it.localizedMessage ?: "Failed to save cloud profile" }
            )
        }
    }

    fun syncNotice(notice: BoardNotice) {
        viewModelScope.launch {
            val res = repository.saveNoticeToCloud(notice)
            _operationMessage.value = res.fold(
                onSuccess = { "Notice synced to your account" },
                onFailure = { it.localizedMessage ?: "Cloud sync failed" }
            )
        }
    }

    fun removeCloudNotice(noticeId: String) {
        viewModelScope.launch {
            val res = repository.removeSavedNoticeFromCloud(noticeId)
            _operationMessage.value = res.fold(
                onSuccess = { "Removed from cloud bookmarks" },
                onFailure = { it.localizedMessage ?: "Delete failed" }
            )
        }
    }

    fun syncApplication(
        applicationNumber: String,
        serviceType: String,
        candidateName: String?,
        notes: String?
    ) {
        viewModelScope.launch {
            val res = repository.saveApplicationRefToCloud(
                applicationNumber = applicationNumber,
                serviceType = serviceType,
                candidateName = candidateName,
                notes = notes
            )
            _operationMessage.value = res.fold(
                onSuccess = { "Application reference synced to cloud" },
                onFailure = { it.localizedMessage ?: "Cloud sync failed" }
            )
        }
    }

    fun removeCloudApplication(applicationNumber: String) {
        viewModelScope.launch {
            val res = repository.removeSavedApplicationFromCloud(applicationNumber)
            _operationMessage.value = res.fold(
                onSuccess = { "Removed from cloud applications" },
                onFailure = { it.localizedMessage ?: "Delete failed" }
            )
        }
    }

    fun clearMessage() {
        _operationMessage.value = null
    }

    private companion object {
        const val TAG = "CloudSyncVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
