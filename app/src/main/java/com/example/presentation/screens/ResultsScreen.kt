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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.components.OfficialPortalNoticeCard
import com.example.models.ExamLevel
import com.example.models.ExamSession
import com.example.repository.BiseCatalogData
import com.example.ui.theme.BiseBrightBlue
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseSecondaryBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.utils.PortalLauncher

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultsScreen(
    recentRollNumber: String,
    onSaveRecentRollNumber: (String) -> Unit,
    onOpenOfficialResultsPortal: (String, String) -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedExam by remember { mutableStateOf(ExamLevel.SSC_2) }
    var selectedSession by remember { mutableStateOf(ExamSession.ANNUAL) }
    var selectedYear by remember { mutableStateOf("2026") }
    var searchTabIndex by remember { mutableIntStateOf(0) } // 0 = Roll Number, 1 = Student Name, 2 = Gazette
    var rollNumberInput by remember(recentRollNumber) { mutableStateOf(recentRollNumber) }
    var studentNameInput by remember { mutableStateOf("") }
    var fatherNameInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val years = listOf("2026", "2025", "2024", "2023", "2022")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OfficialPortalNoticeCard(
                    title = "Official BISE Sargodha Results System",
                    body = "To protect student privacy and ensure 100% authentic marks, this app never fabricates results. Prepare your lookup criteria below and connect directly to results.bisesargodha.edu.pk."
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = BiseSecondaryBlue)
                            Text(
                                text = "1. Select Examination & Session",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExamLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedExam == level,
                                    onClick = { selectedExam = level },
                                    label = { Text(level.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BiseNavy,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("exam_level_${level.name}")
                                )
                            }
                        }

                        Text(
                            text = "Examination Session",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExamSession.entries.forEach { session ->
                                FilterChip(
                                    selected = selectedSession == session,
                                    onClick = { selectedSession = session },
                                    label = { Text(session.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BiseSecondaryBlue,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("exam_session_${session.name}")
                                )
                            }
                        }

                        Text(
                            text = "Examination Year",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            years.forEach { year ->
                                FilterChip(
                                    selected = selectedYear == year,
                                    onClick = { selectedYear = year },
                                    label = {
                                        Text(
                                            year,
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BiseBrightBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "2. Search Official Result",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        TabRow(selectedTabIndex = searchTabIndex) {
                            Tab(
                                selected = searchTabIndex == 0,
                                onClick = { searchTabIndex = 0; validationError = null },
                                text = { Text("Roll Number") }
                            )
                            Tab(
                                selected = searchTabIndex == 1,
                                onClick = { searchTabIndex = 1; validationError = null },
                                text = { Text("Student Name") }
                            )
                            Tab(
                                selected = searchTabIndex == 2,
                                onClick = { searchTabIndex = 2; validationError = null },
                                text = { Text("Gazette / Full") }
                            )
                        }

                        when (searchTabIndex) {
                            0 -> {
                                OutlinedTextField(
                                    value = rollNumberInput,
                                    onValueChange = {
                                        rollNumberInput = it.filter { ch -> ch.isDigit() }.take(10)
                                        validationError = null
                                    },
                                    label = { Text("Enter 6-digit Roll Number") },
                                    placeholder = { Text("e.g., 512345") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    trailingIcon = {
                                        if (rollNumberInput.isNotBlank()) {
                                            TextButton(onClick = {
                                                PortalLauncher.copyToClipboard(context, "Roll Number", rollNumberInput)
                                            }) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Roll Number", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("results_roll_input")
                                )
                            }
                            1 -> {
                                OutlinedTextField(
                                    value = studentNameInput,
                                    onValueChange = { studentNameInput = it; validationError = null },
                                    label = { Text("Student Full Name") },
                                    placeholder = { Text("As registered with BISE Sargodha") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("results_name_input")
                                )
                                OutlinedTextField(
                                    value = fatherNameInput,
                                    onValueChange = { fatherNameInput = it },
                                    label = { Text("Father's Name (if required by portal)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                Text(
                                    text = "Open the official BISE Sargodha Result Gazette & Portal interface to browse institutional or public exam summaries.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        validationError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Selected: ${selectedExam.label} • ${selectedSession.label} ($selectedYear)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Button(
                            onClick = {
                                when (searchTabIndex) {
                                    0 -> {
                                        if (rollNumberInput.length < 5) {
                                            validationError = "Please enter a valid 5–10 digit Roll Number before opening the portal."
                                            return@Button
                                        }
                                        onSaveRecentRollNumber(rollNumberInput)
                                        PortalLauncher.copyToClipboard(context, "Roll Number", rollNumberInput)
                                    }
                                    1 -> {
                                        if (studentNameInput.trim().length < 2) {
                                            validationError = "Please enter the student name to search."
                                            return@Button
                                        }
                                        PortalLauncher.copyToClipboard(context, "Student Name", studentNameInput.trim())
                                    }
                                }
                                onOpenOfficialResultsPortal(
                                    "${selectedExam.shortLabel} ${selectedSession.label} $selectedYear",
                                    BiseCatalogData.OFFICIAL_RESULTS_PORTAL
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BiseNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("check_official_result_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("OPEN OFFICIAL RESULTS PORTAL", fontWeight = FontWeight.Bold)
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
                            text = "Result Utilities & Actions",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "After viewing your official result sheet (Student Name, Father's Name, Roll No., Registration No., Subject-wise Marks, Obtained/Total Marks, Percentage, Grade & Status) on the board portal, use these tools:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { PortalLauncher.openExternalBrowser(context, BiseCatalogData.OFFICIAL_RESULTS_PORTAL) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Browser / Print", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    PortalLauncher.shareText(
                                        context,
                                        "BISE Sargodha Official Results",
                                        "Check ${selectedExam.label} (${selectedSession.label} $selectedYear) official result at ${BiseCatalogData.OFFICIAL_RESULTS_PORTAL}"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share Portal", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenDownloads,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Result Gazettes", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    onOpenOfficialResultsPortal(
                                        "Detailed Result & Marks Sheet",
                                        BiseCatalogData.OFFICIAL_RESULTS_PORTAL
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("View Detailed", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
