package com.example.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MiscellaneousServices
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContactSupport
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MiscellaneousServices
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.components.BiseTopHeader
import com.example.components.OfflineStatusBanner
import com.example.presentation.screens.ContactUsScreen
import com.example.presentation.screens.DownloadsScreen
import com.example.presentation.screens.FaqScreen
import com.example.presentation.screens.HomeScreen
import com.example.presentation.screens.LegalAboutScreen
import com.example.presentation.screens.LinksScreen
import com.example.presentation.screens.MediaScreen
import com.example.presentation.screens.MoreScreen
import com.example.presentation.screens.NoticesScreen
import com.example.presentation.screens.PortalWebViewScreen
import com.example.presentation.screens.ProfileScreen
import com.example.presentation.screens.ResultsScreen
import com.example.presentation.screens.ServiceDetailScreen
import com.example.presentation.screens.ServicesScreen
import com.example.presentation.screens.TrackApplicationScreen
import com.example.presentation.screens.VerificationScreen
import com.example.presentation.viewmodel.MainViewModel
import com.example.repository.BiseCatalogData
import com.example.ui.theme.BiseNavy
import com.example.utils.RewardedAdManager
import com.example.utils.RewardedAdStatus
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

object BiseRoutes {
    const val HOME = "home"
    const val RESULTS = "results"
    const val SERVICES = "services"
    const val SERVICES_WITH_ARG = "services?categoryId={categoryId}"
    const val SERVICE_DETAIL = "service_detail/{serviceId}"
    const val NOTICES = "notices"
    const val MORE = "more"
    const val VERIFICATION = "verification"
    const val TRACK_APPLICATION = "track_application"
    const val DOWNLOADS = "downloads"
    const val MEDIA = "media"
    const val LINKS = "links"
    const val CONTACT = "contact"
    const val FAQ = "faq"
    const val PROFILE = "profile"
    const val LEGAL = "legal/{section}"
    const val PORTAL = "portal?title={title}&url={url}"

    fun servicesRoute(categoryId: String? = null): String =
        if (categoryId.isNullOrBlank()) SERVICES else "services?categoryId=${Uri.encode(categoryId)}"

    fun serviceDetailRoute(serviceId: String): String = "service_detail/${Uri.encode(serviceId)}"

    fun legalRoute(section: String): String = "legal/$section"

    fun portalRoute(title: String, url: String): String =
        "portal?title=${Uri.encode(title)}&url=${Uri.encode(url)}"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val mainTabs = listOf(
    BottomTab(BiseRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomTab(BiseRoutes.RESULTS, "Results", Icons.Rounded.School, Icons.Outlined.School, "nav_results"),
    BottomTab(BiseRoutes.SERVICES, "Services", Icons.Rounded.MiscellaneousServices, Icons.Outlined.MiscellaneousServices, "nav_services"),
    BottomTab(BiseRoutes.NOTICES, "Notices", Icons.Rounded.Campaign, Icons.Outlined.Campaign, "nav_notices"),
    BottomTab(BiseRoutes.MORE, "More", Icons.Rounded.Menu, Icons.Outlined.Menu, "nav_more")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiseAppShell(
    viewModel: MainViewModel,
    currentUser: FirebaseUser?,
    isOnline: Boolean,
    preferences: com.example.repository.AppPreferences,
    notices: List<com.example.models.BoardNotice>,
    bookmarkedIds: Set<String>,
    downloadHistory: List<com.example.database.DownloadRecordEntity>,
    savedApplications: List<com.example.database.LocalSavedApplicationEntity>,
    isRefreshing: Boolean,
    snackbarMessage: String?,
    syncError: String?,
    rewardedAdStatus: RewardedAdStatus,
    deepLinkDestination: String?,
    onDeepLinkConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BiseRoutes.HOME

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(syncError) {
        syncError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncError()
        }
    }

    LaunchedEffect(deepLinkDestination) {
        deepLinkDestination?.let { dest ->
            navController.navigate(dest) { launchSingleTop = true }
            onDeepLinkConsumed()
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openPortal(title: String, url: String) {
        navController.navigate(BiseRoutes.portalRoute(title, url))
    }

    val isPortalFullScreen = currentRoute.startsWith("portal")
    val isTopLevelTab = currentRoute == BiseRoutes.HOME ||
        currentRoute == BiseRoutes.RESULTS ||
        currentRoute.startsWith(BiseRoutes.SERVICES) && !currentRoute.startsWith("service_detail") ||
        currentRoute == BiseRoutes.NOTICES ||
        currentRoute == BiseRoutes.MORE

    val secondaryScreenTitle = when {
        currentRoute == BiseRoutes.VERIFICATION -> "Document Verification"
        currentRoute == BiseRoutes.TRACK_APPLICATION -> "Track Application"
        currentRoute == BiseRoutes.DOWNLOADS -> "Download Center"
        currentRoute == BiseRoutes.MEDIA -> "Press Releases & Media"
        currentRoute == BiseRoutes.LINKS -> "Educational Links"
        currentRoute == BiseRoutes.CONTACT -> "Contact BISE Sargodha"
        currentRoute == BiseRoutes.FAQ -> "Frequently Asked Questions"
        currentRoute == BiseRoutes.PROFILE -> "Profile & Preferences"
        currentRoute.startsWith("legal/privacy") -> "Privacy Policy"
        currentRoute.startsWith("legal/terms") -> "Terms & Conditions"
        currentRoute.startsWith("legal/about") -> "About App"
        currentRoute.startsWith("service_detail") -> "Service Details"
        else -> "BISE Sargodha Connect"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isPortalFullScreen,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Text(
                        text = "BISE Sargodha Connect",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BiseNavy,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "Official Board Companion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    DrawerNavItem("Home", Icons.Rounded.Home) {
                        scope.launch { drawerState.close() }
                        navigateTopTab(BiseRoutes.HOME)
                    }
                    DrawerNavItem("Online Results", Icons.Rounded.School) {
                        scope.launch { drawerState.close() }
                        navigateTopTab(BiseRoutes.RESULTS)
                    }
                    DrawerNavItem("Online Services (A–K)", Icons.Rounded.MiscellaneousServices) {
                        scope.launch { drawerState.close() }
                        navigateTopTab(BiseRoutes.SERVICES)
                    }
                    DrawerNavItem("Document Verification", Icons.Rounded.VerifiedUser) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.VERIFICATION)
                    }
                    DrawerNavItem("Track Application", Icons.Rounded.TrackChanges) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.TRACK_APPLICATION)
                    }
                    DrawerNavItem("Notices & Announcements", Icons.Rounded.Campaign) {
                        scope.launch { drawerState.close() }
                        navigateTopTab(BiseRoutes.NOTICES)
                    }
                    DrawerNavItem("Download Center", Icons.Rounded.Download) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.DOWNLOADS)
                    }
                    DrawerNavItem("Press Releases & Media", Icons.Rounded.Newspaper) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.MEDIA)
                    }
                    DrawerNavItem("Educational Links", Icons.Rounded.Link) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.LINKS)
                    }
                    DrawerNavItem("FAQs", Icons.Rounded.Quiz) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.FAQ)
                    }
                    DrawerNavItem("Contact Us", Icons.Rounded.ContactSupport) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.CONTACT)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    DrawerNavItem("Profile & Preferences", Icons.Rounded.AccountCircle) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.PROFILE)
                    }
                    DrawerNavItem("Privacy Policy", Icons.Rounded.PrivacyTip) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.legalRoute("privacy"))
                    }
                    DrawerNavItem("Terms & Conditions", Icons.Rounded.Gavel) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.legalRoute("terms"))
                    }
                    DrawerNavItem("About Application", Icons.Rounded.Info) {
                        scope.launch { drawerState.close() }
                        navController.navigate(BiseRoutes.legalRoute("about"))
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp && !isPortalFullScreen

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!isPortalFullScreen) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (isTopLevelTab) {
                                BiseTopHeader(
                                    newNoticesCount = notices.count { it.isNewItem },
                                    isSignedIn = currentUser != null,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onNotificationsClick = { navigateTopTab(BiseRoutes.NOTICES) },
                                    onProfileClick = { navController.navigate(BiseRoutes.PROFILE) }
                                )
                            } else if (!currentRoute.startsWith("service_detail")) {
                                CenterAlignedTopAppBar(
                                    title = {
                                        Text(
                                            text = secondaryScreenTitle,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    navigationIcon = {
                                        IconButton(onClick = { navController.popBackStack() }) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Navigate back"
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = BiseNavy,
                                        titleContentColor = Color.White,
                                        navigationIconContentColor = Color.White
                                    )
                                )
                            }
                            OfflineStatusBanner(isOnline = isOnline)
                        }
                    }
                },
                bottomBar = {
                    if (!useNavigationRail && isTopLevelTab) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    BiseRoutes.SERVICES -> currentRoute.startsWith(BiseRoutes.SERVICES)
                                    else -> currentRoute == tab.route
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(Modifier.height(8.dp))
                            mainTabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    BiseRoutes.SERVICES -> currentRoute.startsWith(BiseRoutes.SERVICES)
                                    else -> currentRoute == tab.route
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = BiseRoutes.HOME
                        ) {
                            composable(BiseRoutes.HOME) {
                                HomeScreen(
                                    notices = notices,
                                    bookmarkedIds = bookmarkedIds,
                                    isRefreshing = isRefreshing,
                                    onRefresh = { viewModel.refreshNotices() },
                                    onNavigateToResults = { navigateTopTab(BiseRoutes.RESULTS) },
                                    onNavigateToServices = { navigateTopTab(BiseRoutes.SERVICES) },
                                    onNavigateToServiceCategory = { catId ->
                                        navController.navigate(BiseRoutes.servicesRoute(catId))
                                    },
                                    onNavigateToVerification = { navController.navigate(BiseRoutes.VERIFICATION) },
                                    onNavigateToTracking = { navController.navigate(BiseRoutes.TRACK_APPLICATION) },
                                    onNavigateToNotices = { navigateTopTab(BiseRoutes.NOTICES) },
                                    onNavigateToDownloads = { navController.navigate(BiseRoutes.DOWNLOADS) },
                                    onNavigateToMedia = { navController.navigate(BiseRoutes.MEDIA) },
                                    onNavigateToLinks = { navController.navigate(BiseRoutes.LINKS) },
                                    onNavigateToFaq = { navController.navigate(BiseRoutes.FAQ) },
                                    onNavigateToContact = { navController.navigate(BiseRoutes.CONTACT) },
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onDownloadPdfOrPortal = { notice ->
                                        val target = notice.pdfUrl
                                        if (target != null) {
                                            viewModel.downloadPdfOrNotify(
                                                title = notice.title,
                                                categoryLabel = notice.category.label,
                                                url = target,
                                                onRequirePortalFallback = { t, u -> openPortal(t, u) }
                                            )
                                        } else {
                                            openPortal(notice.title, notice.portalUrl)
                                        }
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) }
                                )
                            }

                            composable(BiseRoutes.RESULTS) {
                                ResultsScreen(
                                    recentRollNumber = preferences.recentRollNumber,
                                    onSaveRecentRollNumber = { viewModel.saveRecentRollNumber(it) },
                                    onOpenOfficialResultsPortal = { title, url -> openPortal(title, url) },
                                    onOpenDownloads = { navController.navigate(BiseRoutes.DOWNLOADS) }
                                )
                            }

                            composable(
                                route = BiseRoutes.SERVICES_WITH_ARG,
                                arguments = listOf(
                                    navArgument("categoryId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { entry ->
                                val categoryId = entry.arguments?.getString("categoryId")
                                ServicesScreen(
                                    initialCategoryId = categoryId,
                                    onSelectService = { svc ->
                                        navController.navigate(BiseRoutes.serviceDetailRoute(svc.id))
                                    },
                                    onOpenVerificationDashboard = {
                                        navController.navigate(BiseRoutes.VERIFICATION)
                                    },
                                    onOpenTracking = {
                                        navController.navigate(BiseRoutes.TRACK_APPLICATION)
                                    }
                                )
                            }

                            composable(
                                route = BiseRoutes.SERVICE_DETAIL,
                                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
                            ) { entry ->
                                val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                                val foundService = BiseCatalogData.serviceCategories
                                    .flatMap { it.services }
                                    .firstOrNull { it.id == serviceId }
                                    ?: BiseCatalogData.serviceCategories.first().services.first()

                                ServiceDetailScreen(
                                    service = foundService,
                                    onBack = { navController.popBackStack() },
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onOpenVerificationDashboard = {
                                        navController.navigate(BiseRoutes.VERIFICATION)
                                    },
                                    onOpenTracking = {
                                        navController.navigate(BiseRoutes.TRACK_APPLICATION)
                                    }
                                )
                            }

                            composable(BiseRoutes.NOTICES) {
                                NoticesScreen(
                                    notices = notices,
                                    bookmarkedIds = bookmarkedIds,
                                    isRefreshing = isRefreshing,
                                    onRefresh = { viewModel.refreshNotices() },
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onDownloadOrOpenPdf = { notice ->
                                        val target = notice.pdfUrl
                                        if (target != null) {
                                            viewModel.downloadPdfOrNotify(
                                                title = notice.title,
                                                categoryLabel = notice.category.label,
                                                url = target,
                                                onRequirePortalFallback = { t, u -> openPortal(t, u) }
                                            )
                                        } else {
                                            openPortal(notice.title, notice.portalUrl)
                                        }
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) }
                                )
                            }

                            composable(BiseRoutes.MORE) {
                                MoreScreen(
                                    adStatus = rewardedAdStatus,
                                    rewardCredits = preferences.rewardCredits,
                                    examPrepUnlocked = preferences.examPrepUnlocked,
                                    onWatchRewardedAd = {
                                        RewardedAdManager.showOrLoadAndShow(
                                            context = context,
                                            onRewardEarned = { amount, type ->
                                                viewModel.onRewardEarned(amount, type)
                                            },
                                            onMessage = { msg ->
                                                viewModel.showAdMessage(msg)
                                            }
                                        )
                                    },
                                    onRetryLoadAd = { viewModel.reloadRewardedAd() },
                                    onOpenVerification = { navController.navigate(BiseRoutes.VERIFICATION) },
                                    onOpenTracking = { navController.navigate(BiseRoutes.TRACK_APPLICATION) },
                                    onOpenDownloads = { navController.navigate(BiseRoutes.DOWNLOADS) },
                                    onOpenMedia = { navController.navigate(BiseRoutes.MEDIA) },
                                    onOpenLinks = { navController.navigate(BiseRoutes.LINKS) },
                                    onOpenFaq = { navController.navigate(BiseRoutes.FAQ) },
                                    onOpenContact = { navController.navigate(BiseRoutes.CONTACT) },
                                    onOpenProfile = { navController.navigate(BiseRoutes.PROFILE) },
                                    onOpenPrivacy = { navController.navigate(BiseRoutes.legalRoute("privacy")) },
                                    onOpenTerms = { navController.navigate(BiseRoutes.legalRoute("terms")) },
                                    onOpenAbout = { navController.navigate(BiseRoutes.legalRoute("about")) }
                                )
                            }

                            composable(BiseRoutes.VERIFICATION) {
                                VerificationScreen(
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onOpenTracking = { navController.navigate(BiseRoutes.TRACK_APPLICATION) }
                                )
                            }

                            composable(BiseRoutes.TRACK_APPLICATION) {
                                TrackApplicationScreen(
                                    savedApplications = savedApplications,
                                    isSignedIn = currentUser != null,
                                    onSaveReference = { num, type, name, notes ->
                                        viewModel.saveApplicationReference(num, type, name, notes)
                                    },
                                    onDeleteReference = { viewModel.deleteApplicationReference(it) },
                                    onOpenTrackingPortal = { title, url -> openPortal(title, url) }
                                )
                            }

                            composable(BiseRoutes.DOWNLOADS) {
                                DownloadsScreen(
                                    liveNotices = notices,
                                    downloadHistory = downloadHistory,
                                    onDownloadDocument = { title, cat, url ->
                                        viewModel.downloadPdfOrNotify(
                                            title = title,
                                            categoryLabel = cat,
                                            url = url,
                                            onRequirePortalFallback = { t, u -> openPortal(t, u) }
                                        )
                                    },
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onDeleteHistoryRecord = { viewModel.deleteDownloadRecord(it) }
                                )
                            }

                            composable(BiseRoutes.MEDIA) {
                                MediaScreen(onOpenPortal = { title, url -> openPortal(title, url) })
                            }

                            composable(BiseRoutes.LINKS) {
                                LinksScreen()
                            }

                            composable(BiseRoutes.CONTACT) {
                                ContactUsScreen(
                                    onOpenPortal = { title, url -> openPortal(title, url) },
                                    onOpenFaq = { navController.navigate(BiseRoutes.FAQ) }
                                )
                            }

                            composable(BiseRoutes.FAQ) {
                                FaqScreen(onOpenPortal = { title, url -> openPortal(title, url) })
                            }

                            composable(BiseRoutes.PROFILE) {
                                ProfileScreen(
                                    currentUser = currentUser,
                                    preferences = preferences,
                                    savedNoticesCount = bookmarkedIds.size,
                                    savedApplicationsCount = savedApplications.size,
                                    downloadHistoryCount = downloadHistory.size,
                                    onSetDarkMode = { viewModel.setDarkMode(it) },
                                    onSetPreferredLanguage = { viewModel.setPreferredLanguage(it) },
                                    onUpdateNotificationPref = { k, v -> viewModel.updateNotificationPref(k, v) },
                                    onOpenNotices = { navigateTopTab(BiseRoutes.NOTICES) },
                                    onOpenDownloads = { navController.navigate(BiseRoutes.DOWNLOADS) },
                                    onOpenTracking = { navController.navigate(BiseRoutes.TRACK_APPLICATION) },
                                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                )
                            }

                            composable(
                                route = BiseRoutes.LEGAL,
                                arguments = listOf(navArgument("section") { type = NavType.StringType })
                            ) { entry ->
                                val section = entry.arguments?.getString("section") ?: "about"
                                LegalAboutScreen(section = section)
                            }

                            composable(
                                route = BiseRoutes.PORTAL,
                                arguments = listOf(
                                    navArgument("title") {
                                        type = NavType.StringType
                                        defaultValue = "Official BISE Sargodha Portal"
                                    },
                                    navArgument("url") {
                                        type = NavType.StringType
                                        defaultValue = BiseCatalogData.OFFICIAL_WEBSITE
                                    }
                                )
                            ) { entry ->
                                val title = entry.arguments?.getString("title") ?: "Official Portal"
                                val url = entry.arguments?.getString("url") ?: BiseCatalogData.OFFICIAL_WEBSITE
                                PortalWebViewScreen(
                                    title = title,
                                    initialUrl = url,
                                    onClose = { navController.popBackStack() },
                                    onDownloadDetected = { t, u ->
                                        viewModel.downloadPdfOrNotify(
                                            title = t,
                                            categoryLabel = "Portal PDF",
                                            url = u,
                                            onRequirePortalFallback = { _, _ -> }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = { Icon(icon, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
