package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.components.EmptyStateView
import com.example.components.OfficialPortalNoticeCard
import com.example.database.LocalSavedApplicationEntity
import com.example.repository.BiseCatalogData
import com.example.ui.theme.BiseBrightBlue
import com.example.ui.theme.BiseGreen
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseOrange
import com.example.ui.theme.BiseRed
import com.example.ui.theme.BiseSecondaryBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.utils.PortalLauncher

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackApplicationScreen(
    savedApplications: List<LocalSavedApplicationEntity>,
    isSignedIn: Boolean,
    onSaveReference: (applicationNumber: String, serviceType: String, candidateName: String, notes: String) -> Unit,
    onDeleteReference: (String) -> Unit,
    onOpenTrackingPortal: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var applicationNumber by remember { mutableStateOf("") }
    var secondaryIdentifier by remember { mutableStateOf("") }
    var candidateName by remember { mutableStateOf("") }
    var selectedServiceType by remember { mutableStateOf("Document Verification") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val serviceTypes = listOf(
        "Document Verification",
        "Migration / NOC",
        "Paper Rechecking",
        "Duplicate Certificate",
        "Student Correction",
        "Online Admission"
    )

    val officialStatusLabels = listOf(
        "Submitted" to BiseSecondaryBlue,
        "Under Process" to BiseBrightBlue,
        "Fee Verification Pending" to BiseOrange,
        "Documents Required" to BiseOrange,
        "Approved" to BiseGreen,
        "Rejected" to BiseRed,
        "Completed" to BiseNavy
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
                OfficialPortalNoticeCard(
                    title = "Live Official Status Lookup",
                    body = "Application statuses are retrieved exclusively from BISE Sargodha's official tracking system (forms.bisesargodha.edu.pk). This app never manufactures or guesses application progress."
                )
            }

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
                            text = "Track Your Board Application",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = applicationNumber,
                            onValueChange = {
                                applicationNumber = it.take(40)
                                validationError = null
                            },
                            label = { Text("Application Number / Form Number *") },
                            placeholder = { Text("Enter official Form or Challan ID") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("track_application_number_input")
                        )

                        OutlinedTextField(
                            value = secondaryIdentifier,
                            onValueChange = { secondaryIdentifier = it.take(30) },
                            label = { Text("CNIC / B-Form / Roll Number (if required)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("track_secondary_id_input")
                        )

                        OutlinedTextField(
                            value = candidateName,
                            onValueChange = { candidateName = it.take(80) },
                            label = { Text("Candidate Name (optional label)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Service Category",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            serviceTypes.forEach { svc ->
                                FilterChip(
                                    selected = selectedServiceType == svc,
                                    onClick = { selectedServiceType = svc },
                                    label = { Text(svc) }
                                )
                            }
                        }

                        validationError?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                val trimmed = applicationNumber.trim()
                                if (trimmed.isEmpty()) {
                                    validationError = "Please enter an Application or Form Number."
                                    return@Button
                                }
                                PortalLauncher.copyToClipboard(context, "Application Number", trimmed)
                                onOpenTrackingPortal("Track Application ($trimmed)", BiseCatalogData.OFFICIAL_FORMS_PORTAL)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BiseNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("track_application_button")
                        ) {
                            Icon(Icons.Rounded.TrackChanges, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("TRACK APPLICATION", fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val trimmed = applicationNumber.trim()
                                    if (trimmed.isEmpty()) {
                                        validationError = "Enter an Application Number to save."
                                    } else {
                                        onSaveReference(
                                            trimmed,
                                            selectedServiceType,
                                            candidateName.trim(),
                                            if (secondaryIdentifier.isNotBlank()) "ID: ${secondaryIdentifier.trim()}" else ""
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_application_ref_button")
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSignedIn) "Save & Cloud Sync" else "Save Reference")
                            }
                            OutlinedButton(
                                onClick = {
                                    PortalLauncher.openExternalBrowser(context, BiseCatalogData.OFFICIAL_FORMS_PORTAL)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("External Portal")
                            }
                        }
                    }
                }
            }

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
                            text = "Official Board Status Reference Guide",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Statuses displayed on the official BISE Sargodha tracking portal correspond to:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            officialStatusLabels.forEach { (label, color) ->
                                Surface(
                                    color = color.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = color,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Saved Application References",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (savedApplications.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No saved application references",
                        subtitle = "Save your Form or Challan number above so you can copy and check its official status quickly anytime."
                    )
                }
            } else {
                items(savedApplications, key = { it.applicationNumber }) { item ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.applicationNumber,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.serviceType + if (item.candidateName.isNotBlank()) " • ${item.candidateName}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                PortalLauncher.copyToClipboard(context, "Application Number", item.applicationNumber)
                                onOpenTrackingPortal("Track ${item.applicationNumber}", BiseCatalogData.OFFICIAL_FORMS_PORTAL)
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy and track", tint = BiseSecondaryBlue)
                            }
                            IconButton(onClick = { onDeleteReference(item.applicationNumber) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove saved reference", tint = BiseRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
