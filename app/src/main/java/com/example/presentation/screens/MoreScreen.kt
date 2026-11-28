package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ContactSupport
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.components.RewardedAdSupportCard
import com.example.ui.theme.BiseSecondaryBlue
import com.example.utils.RewardedAdStatus

data class MoreMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    adStatus: RewardedAdStatus,
    rewardCredits: Int,
    examPrepUnlocked: Boolean,
    onWatchRewardedAd: () -> Unit,
    onRetryLoadAd: () -> Unit,
    onOpenVerification: () -> Unit,
    onOpenTracking: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenLinks: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenContact: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val menuItems = listOf(
        MoreMenuItem("verification", "Document Verification", "Abroad/IBCC, Personal & Departmental", Icons.Rounded.VerifiedUser, onOpenVerification),
        MoreMenuItem("tracking", "Track Application", "Check status & manage saved form IDs", Icons.Rounded.TrackChanges, onOpenTracking),
        MoreMenuItem("downloads", "Download Center", "Date sheets, forms, gazettes & history", Icons.Rounded.Download, onOpenDownloads),
        MoreMenuItem("media", "Press Releases & Media", "Board events, position holders & gallery", Icons.Rounded.Newspaper, onOpenMedia),
        MoreMenuItem("links", "Educational Links", "OCAS, PEEF, IBCC & Punjab Boards", Icons.Rounded.Link, onOpenLinks),
        MoreMenuItem("faq", "Frequently Asked Questions", "Search official board guidance", Icons.Rounded.Quiz, onOpenFaq),
        MoreMenuItem("contact", "Contact BISE Sargodha", "Address, helpline 048-3250041-42 & maps", Icons.Rounded.ContactSupport, onOpenContact),
        MoreMenuItem("profile", "Profile & Preferences", "Optional Google Sign-In, theme & alerts", Icons.Rounded.AccountCircle, onOpenProfile),
        MoreMenuItem("privacy", "Privacy Policy", "Data handling & security transparency", Icons.Rounded.PrivacyTip, onOpenPrivacy),
        MoreMenuItem("terms", "Terms & Conditions", "Official board portal terms", Icons.Rounded.Gavel, onOpenTerms),
        MoreMenuItem("about", "About Application", "App version & board jurisdiction", Icons.Rounded.Info, onOpenAbout)
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "rewarded_ad_card") {
                RewardedAdSupportCard(
                    adStatus = adStatus,
                    rewardCredits = rewardCredits,
                    examPrepUnlocked = examPrepUnlocked,
                    onWatchRewardedAd = onWatchRewardedAd,
                    onRetryLoadAd = onRetryLoadAd
                )
            }
            items(menuItems, key = { it.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = item.onClick)
                        .testTag("more_item_${item.id}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = BiseSecondaryBlue,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
