package com.example.presentation.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.components.OfficialPortalNoticeCard
import com.example.models.UiState
import com.example.presentation.viewmodel.CloudSyncViewModel
import com.example.repository.AppPreferences
import com.example.repository.FirestoreUserRepository
import com.example.ui.theme.BiseGreen
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseSecondaryBlue
import com.example.utils.onGoogleSignInClicked
import com.example.utils.signOutUser
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ProfileScreen(
    currentUser: FirebaseUser?,
    preferences: AppPreferences,
    savedNoticesCount: Int,
    savedApplicationsCount: Int,
    downloadHistoryCount: Int,
    onSetDarkMode: (Boolean) -> Unit,
    onSetPreferredLanguage: (String) -> Unit,
    onUpdateNotificationPref: (String, Boolean) -> Unit,
    onOpenNotices: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenTracking: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                onShowMessage("Notification permission enabled for board alerts")
            } else {
                onShowMessage("Notification permission declined; in-app notices remain active")
            }
        }
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                if (currentUser == null) {
                    SignedOutAccountCard(
                        onSignInClick = { onSuccess, onError, onCancel ->
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = onSuccess,
                                onAuthError = onError,
                                scope = scope,
                                onAuthCancelled = onCancel
                            )
                        },
                        onAuthError = onShowMessage
                    )
                } else {
                    val uid = currentUser.uid
                    key(uid) {
                        val cloudVm: CloudSyncViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val dbId = app.getString(R.string.firestore_database_id)
                                    val firestore = FirebaseFirestore.getInstance(dbId)
                                    CloudSyncViewModel(
                                        repository = FirestoreUserRepository(firestore),
                                        currentUserId = uid
                                    )
                                }
                            }
                        )
                        SignedInCloudProfileSection(
                            user = currentUser,
                            cloudVm = cloudVm,
                            preferences = preferences,
                            onShowMessage = onShowMessage,
                            onSignOut = {
                                signOutUser(credentialManager, scope) {
                                    onShowMessage("Signed out safely")
                                }
                            }
                        )
                    }
                }
            }

            // Quick Personal Records Summary (Works offline & signed out via Room!)
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Your Saved Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(onClick = onOpenNotices, modifier = Modifier.weight(1f)) {
                                Text("Notices ($savedNoticesCount)", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(onClick = onOpenDownloads, modifier = Modifier.weight(1f)) {
                                Text("Downloads ($downloadHistoryCount)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedButton(onClick = onOpenTracking, modifier = Modifier.fillMaxWidth()) {
                            Text("Saved Application References ($savedApplicationsCount)")
                        }
                    }
                }
            }

            // Display & Language Preferences
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "App Display & Language",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Light theme is default for official board readability",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = preferences.darkMode,
                                onCheckedChange = onSetDarkMode,
                                modifier = Modifier.testTag("profile_dark_mode_switch")
                            )
                        }

                        Text("Preferred Language", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = preferences.preferredLanguage == "en",
                                onClick = { onSetPreferredLanguage("en") },
                                label = { Text("English") }
                            )
                            FilterChip(
                                selected = preferences.preferredLanguage == "ur",
                                onClick = { onSetPreferredLanguage("ur") },
                                label = { Text("اردو (Urdu-Ready)") }
                            )
                        }
                    }
                }
            }

            // Notification Preferences
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Notification Categories",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Allow Alerts", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        NotificationToggleRow("Results Announcements", preferences.notifyResults) {
                            onUpdateNotificationPref("results", it)
                        }
                        NotificationToggleRow("Admission Schedules", preferences.notifyAdmissions) {
                            onUpdateNotificationPref("admissions", it)
                        }
                        NotificationToggleRow("Date Sheets", preferences.notifyDateSheets) {
                            onUpdateNotificationPref("dateSheets", it)
                        }
                        NotificationToggleRow("Roll Number Slips", preferences.notifyRollSlips) {
                            onUpdateNotificationPref("rollSlips", it)
                        }
                        NotificationToggleRow("Press Releases", preferences.notifyPressReleases) {
                            onUpdateNotificationPref("pressReleases", it)
                        }
                        NotificationToggleRow("Tenders & Procurement", preferences.notifyTenders) {
                            onUpdateNotificationPref("tenders", it)
                        }
                    }
                }
            }

            item {
                OfficialPortalNoticeCard(
                    title = "Privacy & Optional Account Notice",
                    body = "All public board services (Results, E-Services, Verification, Tracking, Notices, Downloads) work without an account. Board portal logins and payment credentials are never stored in this app."
                )
            }
        }
    }
}

@Composable
private fun SignedOutAccountCard(
    onSignInClick: (onSuccess: () -> Unit, onError: (String) -> Unit, onCancel: () -> Unit) -> Unit,
    onAuthError: (String) -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = BiseNavy.copy(alpha = 0.1f),
                    shape = CircleShape,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = BiseNavy,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Optional Student / Parent Account",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sign in with Google to sync saved notices, application references, and profile preferences across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    isLoading = true
                    onSignInClick(
                        { isLoading = false },
                        { msg -> isLoading = false; onAuthError(msg) },
                        { isLoading = false }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = BiseNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.CloudSync, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign in with Google", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SignedInCloudProfileSection(
    user: FirebaseUser,
    cloudVm: CloudSyncViewModel,
    preferences: AppPreferences,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val profileState by cloudVm.profileState.collectAsStateWithLifecycle()
    val cloudNoticesState by cloudVm.savedNoticesState.collectAsStateWithLifecycle()
    val cloudAppsState by cloudVm.savedApplicationsState.collectAsStateWithLifecycle()
    val operationMessage by cloudVm.operationMessage.collectAsStateWithLifecycle()
    val isSaving by cloudVm.isSaving.collectAsStateWithLifecycle()

    LaunchedEffect(operationMessage) {
        operationMessage?.let {
            onShowMessage(it)
            cloudVm.clearMessage()
        }
    }

    val loadedProfile = (profileState as? UiState.Success)?.data
    var fullName by remember(loadedProfile, user.displayName) {
        mutableStateOf(loadedProfile?.fullName?.ifBlank { null } ?: user.displayName ?: "BISE User")
    }
    var email by remember(loadedProfile, user.email) {
        mutableStateOf(loadedProfile?.email?.ifBlank { null } ?: user.email ?: "")
    }
    var mobileNumber by remember(loadedProfile) {
        mutableStateOf(loadedProfile?.mobileNumber ?: "")
    }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = BiseGreen)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = BiseSecondaryBlue
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sign Out")
                }
            }

            if (profileState is UiState.Error) {
                Text(
                    text = (profileState as UiState.Error).message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it.take(100) },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(120) },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = { mobileNumber = it.take(25) },
                label = { Text("Mobile Number (optional)") },
                placeholder = { Text("03XX-XXXXXXX") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val syncedNoticesCount = (cloudNoticesState as? UiState.Success)?.data?.size ?: 0
            val syncedAppsCount = (cloudAppsState as? UiState.Success)?.data?.size ?: 0
            Text(
                text = "Cloud Synced: $syncedNoticesCount notices • $syncedAppsCount application references",
                style = MaterialTheme.typography.labelMedium,
                color = BiseSecondaryBlue
            )

            Button(
                onClick = {
                    cloudVm.saveProfile(
                        fullName = fullName,
                        email = email,
                        mobileNumber = mobileNumber.ifBlank { null },
                        preferredLanguage = preferences.preferredLanguage,
                        notifyResults = preferences.notifyResults,
                        notifyAdmissions = preferences.notifyAdmissions,
                        notifyDateSheets = preferences.notifyDateSheets,
                        notifyRollSlips = preferences.notifyRollSlips,
                        notifyPressReleases = preferences.notifyPressReleases,
                        notifyTenders = preferences.notifyTenders
                    )
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = BiseNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_cloud_profile_button")
            ) {
                Text(if (isSaving) "Saving..." else "Update Cloud Profile")
            }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
