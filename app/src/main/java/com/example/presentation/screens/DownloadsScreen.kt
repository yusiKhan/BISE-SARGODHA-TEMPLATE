package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.components.EmptyStateView
import com.example.database.DownloadRecordEntity
import com.example.models.BoardNotice
import com.example.models.DownloadCategory
import com.example.repository.BiseCatalogData
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseRed
import com.example.ui.theme.BiseSecondaryBlue
import com.example.utils.PortalLauncher
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DownloadsScreen(
    liveNotices: List<BoardNotice>,
    downloadHistory: List<DownloadRecordEntity>,
    onDownloadDocument: (title: String, categoryLabel: String, url: String) -> Unit,
    onOpenPortal: (title: String, url: String) -> Unit,
    onDeleteHistoryRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Library, 1 = History
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(DownloadCategory.ALL) }

    val combinedCatalog = remember(liveNotices) {
        val livePdfs = liveNotices.filter { it.pdfUrl != null }.map { notice ->
            com.example.models.DownloadCatalogItem(
                id = "live_dl_${notice.id}",
                title = notice.title,
                category = when (notice.category) {
                    com.example.models.NoticeCategory.DATE_SHEETS -> DownloadCategory.DATE_SHEETS
                    com.example.models.NoticeCategory.RESULTS -> DownloadCategory.RESULT_GAZETTES
                    com.example.models.NoticeCategory.ADMISSIONS -> DownloadCategory.ADMISSION_FORMS
                    com.example.models.NoticeCategory.ROLL_SLIPS -> DownloadCategory.ROLL_SLIP_INSTRUCTIONS
                    else -> DownloadCategory.NOTIFICATIONS
                },
                description = notice.summary,
                url = notice.pdfUrl ?: notice.portalUrl,
                isDirectPdf = true,
                updatedLabel = notice.publishedDate
            )
        }
        livePdfs + BiseCatalogData.downloadCatalog
    }

    val filteredCatalog = remember(combinedCatalog, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        combinedCatalog.filter { item ->
            val matchCat = selectedCategory == DownloadCategory.ALL || item.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TabRow(selectedTabIndex = tabIndex) {
                    Tab(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0 },
                        text = { Text("Downloads Library") }
                    )
                    Tab(
                        selected = tabIndex == 1,
                        onClick = { tabIndex = 1 },
                        text = { Text("Download History (${downloadHistory.size})") }
                    )
                }
            }

            if (tabIndex == 0) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search forms, date sheets, gazettes") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("downloads_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DownloadCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BiseNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                if (filteredCatalog.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No matching documents",
                            subtitle = "Try clearing your search or select 'All' categories."
                        )
                    }
                } else {
                    items(filteredCatalog, key = { it.id }) { item ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${item.category.label} • ${item.updatedLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BiseSecondaryBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (item.isDirectPdf) {
                                                onDownloadDocument(item.title, item.category.label, item.url)
                                            } else {
                                                onOpenPortal(item.title, item.url)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BiseNavy),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            if (item.isDirectPdf) Icons.Rounded.Download else Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (item.isDirectPdf) "Download PDF" else "Open Portal")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            PortalLauncher.shareText(
                                                context,
                                                item.title,
                                                "${item.title}\n${item.url}"
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (downloadHistory.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No downloaded PDFs yet",
                            subtitle = "Direct PDF circulars and date sheets downloaded in the app appear here for quick offline viewing and sharing."
                        )
                    }
                } else {
                    items(downloadHistory, key = { it.id }) { record ->
                        val file = remember(record.localUri) { File(record.localUri) }
                        val formattedDate = remember(record.downloadedAtMillis) {
                            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                                .format(Date(record.downloadedAtMillis))
                        }
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Description, contentDescription = null, tint = BiseSecondaryBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = record.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${record.categoryLabel} • $formattedDate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteHistoryRecord(record.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete history entry", tint = BiseRed)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { PortalLauncher.openLocalPdf(context, file) }) {
                                        Text("Open PDF")
                                    }
                                    OutlinedButton(onClick = { PortalLauncher.shareLocalPdf(context, file, record.title) }) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share PDF")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
