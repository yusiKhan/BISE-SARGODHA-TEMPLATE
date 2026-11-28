package com.example.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.unit.dp
import com.example.components.EmptyStateView
import com.example.components.LoadingSkeletonList
import com.example.components.NoticeBoardCard
import com.example.models.BoardNotice
import com.example.models.NoticeCategory
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseSecondaryBlue
import com.example.utils.PortalLauncher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticesScreen(
    notices: List<BoardNotice>,
    bookmarkedIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenPortal: (String, String) -> Unit,
    onDownloadOrOpenPdf: (BoardNotice) -> Unit,
    onToggleBookmark: (BoardNotice) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(NoticeCategory.ALL) }
    var selectedYear by remember { mutableStateOf("All Years") }
    var bookmarkedOnly by remember { mutableStateOf(false) }

    val years = remember(notices) {
        listOf("All Years") + notices.map { it.year }.distinct().sortedDescending()
    }

    val filtered = remember(notices, searchQuery, selectedCategory, selectedYear, bookmarkedOnly, bookmarkedIds) {
        val q = searchQuery.trim().lowercase()
        notices.filter { item ->
            val matchCat = selectedCategory == NoticeCategory.ALL || item.category == selectedCategory
            val matchYear = selectedYear == "All Years" || item.year == selectedYear
            val matchBookmark = !bookmarkedOnly || item.id in bookmarkedIds
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.summary.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)
            matchCat && matchYear && matchBookmark && matchQuery
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search notices, date sheets, schedules") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notices_search_input")
                        )
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("notices_refresh_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh notices from portal")
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = bookmarkedOnly,
                                onClick = { bookmarkedOnly = !bookmarkedOnly },
                                label = { Text("Saved (${bookmarkedIds.size})") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BiseSecondaryBlue,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                        items(NoticeCategory.entries) { cat ->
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

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(years) { yr ->
                            FilterChip(
                                selected = selectedYear == yr,
                                onClick = { selectedYear = yr },
                                label = { Text(yr) }
                            )
                        }
                    }
                }

                if (isRefreshing && filtered.isEmpty()) {
                    item { LoadingSkeletonList(count = 3) }
                } else if (filtered.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No announcements found",
                            subtitle = "Clear your search filter or pull down to refresh live circulars from bisesargodha.edu.pk."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { notice ->
                        NoticeBoardCard(
                            notice = notice,
                            isBookmarked = notice.id in bookmarkedIds,
                            onOpenPortal = { onOpenPortal(notice.title, notice.portalUrl) },
                            onDownloadOrOpenPdf = { onDownloadOrOpenPdf(notice) },
                            onToggleBookmark = { onToggleBookmark(notice) },
                            onShare = {
                                PortalLauncher.shareText(
                                    context,
                                    notice.title,
                                    "${notice.title}\n${notice.summary}\nOfficial link: ${notice.pdfUrl ?: notice.portalUrl}"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
