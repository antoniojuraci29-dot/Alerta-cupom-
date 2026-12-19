package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.CupomAlertaRepository
import com.example.data.LiveCoupon
import com.example.data.StoreBrand
import com.example.notifications.CouponNotificationHelper
import com.example.ui.components.AdvancedFilterBottomSheet
import com.example.ui.components.CouponDetailBottomSheet
import com.example.ui.components.CreateAlertBottomSheet
import com.example.ui.components.NotificationsInboxSheet
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.UrgentCoral
import com.example.viewmodel.AppTab
import com.example.viewmodel.CupomAlertaViewModel
import com.example.viewmodel.QuickFilterChip
import com.example.viewmodel.UiState
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(AppTab.SEARCH, R.string.nav_search, Icons.Filled.Search, Icons.Outlined.Search),
    NavDestination(AppTab.ALERTS, R.string.nav_alerts, Icons.Filled.Notifications, Icons.Outlined.Notifications),
    NavDestination(AppTab.SAVED, R.string.nav_saved, Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    NavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun AuthenticatedCupomAlertaApp(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CupomAlertaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CupomAlertaViewModel(
                    repository = CupomAlertaRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                    initialEmail = userEmail
                )
            }
        }
    )

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val alertsState by viewModel.alertsState.collectAsStateWithLifecycle()
    val savedState by viewModel.savedCouponsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()
    val advancedFilters by viewModel.advancedFilters.collectAsStateWithLifecycle()
    val liveCoupons by viewModel.liveCoupons.collectAsStateWithLifecycle()
    val isScanningRadar by viewModel.isScanningRadar.collectAsStateWithLifecycle()
    val lastUpdatedLabel by viewModel.lastUpdatedLabel.collectAsStateWithLifecycle()

    val alerts = (alertsState as? UiState.Success)?.data.orEmpty()
    val savedCoupons = (savedState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    val savedCouponIds = remember(savedCoupons) { savedCoupons.map { it.couponId }.toSet() }
    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val filteredCoupons = remember(liveCoupons, alerts, searchQuery, selectedChip, advancedFilters) {
        viewModel.computeFilteredCoupons(liveCoupons, alerts, searchQuery, selectedChip, advancedFilters)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateAlertSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var inspectedCoupon by remember { mutableStateOf<LiveCoupon?>(null) }

    LaunchedEffect(Unit) {
        CouponNotificationHelper.ensureChannel(context)
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back button returns from secondary tabs to Home
    BackHandler(enabled = selectedTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    fun copyToClipboard(code: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("CupomAlerta", code))
    }

    fun openStoreUrl(url: String?) {
        val target = url?.takeIf { it.startsWith("https://") } ?: return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun shareCoupon(coupon: LiveCoupon) {
        val shareText = "CupomAlerta • ${coupon.store.displayName}: ${coupon.heroTitle}\nCódigo: ${coupon.code}\n${coupon.conditionText}\n${coupon.store.storeUrl}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Compartilhar cupom"))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavRail = maxWidth >= 600.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(
                modifier = contentModifier
                    .fillMaxSize()
                    .background(ObsidianBg),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                ) {
                    when (selectedTab) {
                        AppTab.HOME -> HomeScreen(
                            searchQuery = searchQuery,
                            selectedChip = selectedChip,
                            advancedFilters = advancedFilters,
                            filteredCoupons = filteredCoupons,
                            alerts = alerts,
                            savedCouponIds = savedCouponIds,
                            unreadNotificationCount = unreadCount,
                            lastUpdatedLabel = lastUpdatedLabel,
                            isScanningRadar = isScanningRadar,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectChip = viewModel::selectQuickChip,
                            onOpenFilters = { showFilterSheet = true },
                            onOpenNotifications = { showNotificationsSheet = true },
                            onOpenSavedTab = { viewModel.selectTab(AppTab.SAVED) },
                            onCopyHeroCode = { coupon ->
                                copyToClipboard(coupon.code)
                                viewModel.onCouponCopied(coupon.code, coupon.estimatedBrlSavings)
                            },
                            onCopyAndGoStore = { coupon ->
                                copyToClipboard(coupon.code)
                                viewModel.onCouponCopied(coupon.code, coupon.estimatedBrlSavings)
                                openStoreUrl(coupon.store.storeUrl)
                            },
                            onToggleSaveCoupon = { coupon ->
                                viewModel.toggleSaveCoupon(coupon, savedCouponIds.contains(coupon.id))
                            },
                            onClickCouponDetail = { coupon -> inspectedCoupon = coupon },
                            onScanLiveRadar = {
                                viewModel.scanLiveRadar { matchedCoupon, ruleTitle ->
                                    CouponNotificationHelper.postCouponAlert(
                                        context = context,
                                        coupon = matchedCoupon,
                                        matchedRuleTitle = ruleTitle
                                    )
                                }
                            },
                            onToggleAlertRule = viewModel::toggleAlertRule,
                            onOpenCreateAlert = { showCreateAlertSheet = true },
                            onResetFilters = viewModel::resetFilters
                        )

                        AppTab.SEARCH -> SearchScreen(
                            searchQuery = searchQuery,
                            allCoupons = liveCoupons,
                            filteredCoupons = filteredCoupons,
                            savedCouponIds = savedCouponIds,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectStoreFilter = { brand ->
                                viewModel.selectQuickChip(QuickFilterChip.Store(brand))
                                viewModel.selectTab(AppTab.HOME)
                            },
                            onCopyAndGoStore = { coupon ->
                                copyToClipboard(coupon.code)
                                viewModel.onCouponCopied(coupon.code, coupon.estimatedBrlSavings)
                                openStoreUrl(coupon.store.storeUrl)
                            },
                            onToggleSaveCoupon = { coupon ->
                                viewModel.toggleSaveCoupon(coupon, savedCouponIds.contains(coupon.id))
                            },
                            onClickCouponDetail = { coupon -> inspectedCoupon = coupon }
                        )

                        AppTab.ALERTS -> AlertsScreen(
                            alerts = alerts,
                            notifications = notifications,
                            isScanningRadar = isScanningRadar,
                            onToggleAlertRule = viewModel::toggleAlertRule,
                            onDeleteAlertRule = viewModel::deleteAlertRule,
                            onOpenCreateAlert = { showCreateAlertSheet = true },
                            onScanLiveRadar = {
                                viewModel.scanLiveRadar { matchedCoupon, ruleTitle ->
                                    CouponNotificationHelper.postCouponAlert(
                                        context = context,
                                        coupon = matchedCoupon,
                                        matchedRuleTitle = ruleTitle
                                    )
                                }
                            },
                            onMarkNotificationRead = viewModel::markNotificationRead,
                            onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead(notifications) },
                            onCopyNotificationCode = { notif ->
                                copyToClipboard(notif.code)
                                viewModel.onCouponCopied(notif.code, 30.0)
                            },
                            onDeleteNotification = viewModel::deleteNotification
                        )

                        AppTab.SAVED -> SavedScreen(
                            savedCoupons = savedCoupons,
                            onCopyAndOpen = { saved ->
                                copyToClipboard(saved.code)
                                viewModel.onCouponCopied(saved.code, 35.0)
                                openStoreUrl(saved.storeUrl ?: StoreBrand.fromName(saved.store)?.storeUrl)
                            },
                            onCopyCodeOnly = { saved ->
                                copyToClipboard(saved.code)
                                viewModel.onCouponCopied(saved.code, 35.0)
                            },
                            onRemoveSaved = viewModel::removeSavedCoupon
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            displayName = profile?.displayName
                                ?: userDisplayName
                                ?: "Caçador de Cupons",
                            email = profile?.email ?: userEmail,
                            profile = profile,
                            activeAlertsCount = alerts.count { it.active },
                            savedCount = savedCoupons.size,
                            onUpdatePreferences = viewModel::updateNotificationPreferences,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            }
                        )
                    }
                }
            }
        }

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CardSurfaceElevated,
                        contentColor = TextPrimary,
                        actionColor = AmberLight
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    Box {
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        NavigationBar(
                            containerColor = NavBarSurface,
                            contentColor = TextPrimary,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            appDestinations.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                            badgeCount = if (dest.tab == AppTab.ALERTS) unreadCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextPrimary,
                                        selectedTextColor = TextPrimary,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                        indicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (useNavRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = NavBarSurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        appDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                        badgeCount = if (dest.tab == AppTab.ALERTS) unreadCount else 0
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AmberPrimary,
                                    selectedTextColor = AmberLight,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = Color.Transparent
                                )
                            )
                        }
                    }
                    mainContent(Modifier.weight(1f))
                }
            } else {
                mainContent(Modifier.padding(innerPadding))
            }
        }
    }

    if (showCreateAlertSheet) {
        CreateAlertBottomSheet(
            onDismiss = { showCreateAlertSheet = false },
            onSave = viewModel::createAlertRule
        )
    }

    if (showFilterSheet) {
        AdvancedFilterBottomSheet(
            currentFilters = advancedFilters,
            onApply = viewModel::updateAdvancedFilters,
            onReset = viewModel::resetFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsInboxSheet(
            notifications = notifications,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = { viewModel.markAllNotificationsRead(notifications) },
            onCopyCode = { notif ->
                copyToClipboard(notif.code)
                viewModel.onCouponCopied(notif.code, 30.0)
            },
            onDelete = viewModel::deleteNotification,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    inspectedCoupon?.let { coupon ->
        CouponDetailBottomSheet(
            coupon = coupon,
            isSaved = savedCouponIds.contains(coupon.id),
            onDismiss = { inspectedCoupon = null },
            onCopyOnly = {
                copyToClipboard(coupon.code)
                viewModel.onCouponCopied(coupon.code, coupon.estimatedBrlSavings)
            },
            onCopyAndOpenStore = {
                copyToClipboard(coupon.code)
                viewModel.onCouponCopied(coupon.code, coupon.estimatedBrlSavings)
                openStoreUrl(coupon.store.storeUrl)
            },
            onToggleSave = {
                viewModel.toggleSaveCoupon(coupon, savedCouponIds.contains(coupon.id))
            },
            onShare = { shareCoupon(coupon) }
        )
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int
) {
    Box {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(UrgentCoral),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
