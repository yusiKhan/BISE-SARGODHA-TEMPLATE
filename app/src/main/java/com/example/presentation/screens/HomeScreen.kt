package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContactSupport
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.components.AnnouncementTicker
import com.example.components.LoadingSkeletonList
import com.example.components.NoticeBoardCard
import com.example.models.BoardNotice
import com.example.models.NoticeCategory
import com.example.models.PressReleaseItem
import com.example.models.ServiceCategoryGroup
import com.example.repository.BiseCatalogData
import com.example.ui.theme.BiseBrightBlue
import com.example.ui.theme.BiseCyan
import com.example.ui.theme.BiseGreen
import com.example.ui.theme.BiseNavy
import com.example.ui.theme.BiseNavyDeep
import com.example.ui.theme.BiseOrange
import com.example.ui.theme.BiseSecondaryBlue
import com.example.utils.PortalLauncher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    notices: List<BoardNotice>,
    bookmarkedIds: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onNavigateToResults: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToServiceCategory: (String) -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToTracking: () -> Unit,
    onNavigateToNotices: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToLinks: () -> Unit,
    onNavigateToFaq: () -> Unit,
    onNavigateToContact: () -> Unit,
    onOpenPortal: (String, String) -> Unit,
    onDownloadPdfOrPortal: (BoardNotice) -> Unit,
    onToggleBookmark: (BoardNotice) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showChairmanDialog by remember { mutableStateOf(false) }
    var selectedPressRelease by remember { mutableStateOf<PressReleaseItem?>(null) }
    var selectedNoticeCategory by remember { mutableStateOf(NoticeCategory.ALL) }

    val filteredNotices = remember(notices, selectedNoticeCategory) {
        val list = if (selectedNoticeCategory == NoticeCategory.ALL) {
            notices
        } else {
            notices.filter { it.category == selectedNoticeCategory }
        }
        list.take(5)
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
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    AnnouncementTicker(announcements = BiseCatalogData.tickerAnnouncements)
                }

                // B. Welcome Banner
                item {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(
                                Brush.linearGradient(
                                    listOf(BiseNavyDeep, BiseNavy, BiseSecondaryBlue, BiseBrightBlue)
                                )
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "BISE Sargodha Campus Illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.24f)
                        )
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = BiseCyan.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "OFFICIAL DIGITAL PORTAL COMPANION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "BOARD OF INTERMEDIATE & SECONDARY EDUCATION SARGODHA",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Serving Sargodha, Khushab, Mianwali & Bhakkar — Results, E-Services, Verification & Official Circulars.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenPortal("BISE Sargodha Official", BiseCatalogData.OFFICIAL_WEBSITE) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.testTag("home_official_website_button")
                                ) {
                                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Official Website", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // C. Three Main Service Cards
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeaderRow(
                            title = "Core Board Services",
                            actionLabel = null,
                            onAction = {}
                        )
                        HeroServiceCard(
                            icon = Icons.Rounded.School,
                            accentColor = BiseSecondaryBlue,
                            title = "Online Results",
                            subtitle = "Check SSC & HSSC examination results",
                            buttonLabel = "CHECK RESULTS",
                            testTag = "home_card_results",
                            onClick = onNavigateToResults
                        )
                        HeroServiceCard(
                            icon = Icons.Rounded.Computer,
                            accentColor = BiseBrightBlue,
                            title = "Online Services",
                            subtitle = "Apply for registration, admissions, slips & NOC",
                            buttonLabel = "APPLY ONLINE",
                            testTag = "home_card_services",
                            onClick = onNavigateToServices
                        )
                        HeroServiceCard(
                            icon = Icons.Rounded.VerifiedUser,
                            accentColor = BiseGreen,
                            title = "Document Verification",
                            subtitle = "Verify academic documents (IBCC / Domestic / Dept.)",
                            buttonLabel = "VERIFY NOW",
                            testTag = "home_card_verification",
                            onClick = onNavigateToVerification
                        )
                    }
                }

                // Quick Actions Strip
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            QuickUtilityPill(
                                icon = Icons.Rounded.TrackChanges,
                                label = "Track Application",
                                tag = "quick_track",
                                onClick = onNavigateToTracking
                            )
                        }
                        item {
                            QuickUtilityPill(
                                icon = Icons.Rounded.Download,
                                label = "Downloads",
                                tag = "quick_downloads",
                                onClick = onNavigateToDownloads
                            )
                        }
                        item {
                            QuickUtilityPill(
                                icon = Icons.Rounded.Quiz,
                                label = "FAQs",
                                tag = "quick_faq",
                                onClick = onNavigateToFaq
                            )
                        }
                        item {
                            QuickUtilityPill(
                                icon = Icons.Rounded.ContactSupport,
                                label = "Contact Board",
                                tag = "quick_contact",
                                onClick = onNavigateToContact
                            )
                        }
                    }
                }

                // D. Chairman Message Card
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = BiseNavy,
                                    shape = CircleShape,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalance,
                                            contentDescription = "BISE Sargodha Office of the Chairman",
                                            tint = BiseCyan,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = BiseCatalogData.chairmanHeading,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = BiseCatalogData.chairmanDesignation,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BiseSecondaryBlue
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = BiseCatalogData.chairmanPreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { showChairmanDialog = true },
                                    modifier = Modifier.testTag("chairman_read_more_button")
                                ) {
                                    Text("Read Full Message")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                // E. Press Releases
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = "Press Releases & Media",
                            actionLabel = "View All Press Releases",
                            onAction = onNavigateToMedia,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(BiseCatalogData.pressReleases, key = { it.id }) { item ->
                                Card(
                                    modifier = Modifier
                                        .width(268.dp)
                                        .clickable { selectedPressRelease = item }
                                        .testTag("press_card_${item.id}"),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_press_campus),
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(112.dp)
                                        )
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${item.category} • ${item.publishedDate}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BiseSecondaryBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Read More →",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = BiseBrightBlue,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // F. Notice Board
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeaderRow(
                            title = "Notice Board",
                            actionLabel = "View All Announcements",
                            onAction = onNavigateToNotices
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val homeCategories = listOf(
                                NoticeCategory.ALL,
                                NoticeCategory.PRESS_RELEASES,
                                NoticeCategory.DATE_SHEETS,
                                NoticeCategory.ADMISSIONS,
                                NoticeCategory.TENDERS,
                                NoticeCategory.RESULTS,
                                NoticeCategory.GENERAL
                            )
                            items(homeCategories) { cat ->
                                FilterChip(
                                    selected = selectedNoticeCategory == cat,
                                    onClick = { selectedNoticeCategory = cat },
                                    label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BiseNavy,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        if (isRefreshing && notices.isEmpty()) {
                            LoadingSkeletonList(count = 2)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredNotices.forEach { notice ->
                                    NoticeBoardCard(
                                        notice = notice,
                                        isBookmarked = notice.id in bookmarkedIds,
                                        onOpenPortal = { onOpenPortal(notice.title, notice.portalUrl) },
                                        onDownloadOrOpenPdf = { onDownloadPdfOrPortal(notice) },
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

                // I. E-Services Section
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeaderRow(
                            title = "E-Services Directory",
                            actionLabel = "All Services",
                            onAction = onNavigateToServices
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BiseCatalogData.serviceCategories.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { group ->
                                        EServiceCompactCard(
                                            group = group,
                                            onClick = { onNavigateToServiceCategory(group.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // G. Educational Links
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = "Educational Links",
                            actionLabel = "View All",
                            onAction = onNavigateToLinks,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(BiseCatalogData.educationalLinks, key = { it.id }) { link ->
                                Surface(
                                    modifier = Modifier
                                        .width(168.dp)
                                        .clickable { PortalLauncher.openExternalBrowser(context, link.url) }
                                        .testTag("home_edu_link_${link.id}"),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = BiseNavy,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = link.shortCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = link.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = link.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BiseSecondaryBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // H. Social Media
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Official Social & Support Channels",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(BiseCatalogData.socialLinks, key = { it.id }) { social ->
                                    OutlinedButton(
                                        onClick = {
                                            if (social.isEmail) {
                                                PortalLauncher.sendEmail(context, social.url)
                                            } else {
                                                PortalLauncher.openExternalBrowser(context, social.url)
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("social_${social.id}")
                                    ) {
                                        Icon(
                                            imageVector = when (social.id) {
                                                "email" -> Icons.Rounded.Email
                                                "yt" -> Icons.Rounded.PlayCircle
                                                "fb" -> Icons.Rounded.Share
                                                else -> Icons.Rounded.Language
                                            },
                                            contentDescription = social.label,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(social.label, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChairmanDialog) {
        AlertDialog(
            onDismissRequest = { showChairmanDialog = false },
            title = { Text(BiseCatalogData.chairmanHeading) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = BiseCatalogData.chairmanDesignation,
                        style = MaterialTheme.typography.labelMedium,
                        color = BiseSecondaryBlue
                    )
                    Text(
                        text = BiseCatalogData.chairmanFullMessage,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showChairmanDialog = false
                    onOpenPortal("BISE Sargodha Official", BiseCatalogData.OFFICIAL_WEBSITE)
                }) {
                    Text("Visit Official Site")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChairmanDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    selectedPressRelease?.let { press ->
        AlertDialog(
            onDismissRequest = { selectedPressRelease = null },
            title = { Text(press.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${press.category} • ${press.publishedDate}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BiseSecondaryBlue
                    )
                    Text(press.fullBody, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val url = press.sourceUrl
                    val title = press.title
                    selectedPressRelease = null
                    onOpenPortal(title, url)
                }) {
                    Text("Open Official Source")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPressRelease = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun HeroServiceCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = buttonLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickUtilityPill(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = BiseSecondaryBlue, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun EServiceCompactCard(
    group: ServiceCategoryGroup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("home_eservice_${group.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = BiseNavyContainerFallback,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = group.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = BiseNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "${group.services.size} services",
                    style = MaterialTheme.typography.labelSmall,
                    color = BiseSecondaryBlue
                )
            }
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = group.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val BiseNavyContainerFallback = Color(0xFFD6E6FA)

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = BiseSecondaryBlue
                )
            }
        }
    }
}
